package com.mobile.automation.utils;

import com.mobile.automation.config.TestConfig;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Reads Bynfor register CAPTCHA text from a PNG (element screenshot). */
public final class CaptchaOcrReader {

  private static final Logger LOG = LoggerFactory.getLogger(CaptchaOcrReader.class);

  private static final List<String> TESSERACT_CANDIDATES =
      List.of(
          "C:\\Program Files\\Tesseract-OCR\\tesseract.exe",
          "C:\\Program Files (x86)\\Tesseract-OCR\\tesseract.exe",
          "/usr/bin/tesseract",
          "/usr/local/bin/tesseract");

  private CaptchaOcrReader() {}

  public static String readPngBytes(byte[] pngBytes) {
    try {
      Path image = Files.createTempFile("bynfor-captcha-", ".png");
      Files.write(image, pngBytes);
      try {
        return runTesseract(image).replaceAll("\\s+", "");
      } finally {
        Files.deleteIfExists(image);
      }
    } catch (IOException e) {
      throw new IllegalStateException("Failed to run OCR on captcha image", e);
    }
  }

  private static String runTesseract(Path image) throws IOException {
    String executable = resolveTesseractExecutable();
    ProcessBuilder builder =
        new ProcessBuilder(
            executable,
            image.toAbsolutePath().toString(),
            "stdout",
            "-l",
            "eng",
            "--psm",
            "7",
            "-c",
            "tessedit_char_whitelist=ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789");
    builder.redirectErrorStream(true);
    Process process = builder.start();
    String output;
    try (var in = process.getInputStream()) {
      output = new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
    try {
      int exit = process.waitFor();
      if (exit != 0) {
        throw new IllegalStateException(
            "Tesseract exited with code " + exit + ". Output: " + output.trim());
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Tesseract interrupted", e);
    }
    String text = output.trim();
    LOG.info("CAPTCHA OCR result: {}", text);
    return text;
  }

  static String resolveTesseractExecutable() {
    String configured = TestConfig.get("tesseract.executable");
    if (!configured.isBlank() && Files.isExecutable(Path.of(configured))) {
      return configured;
    }
    String onPath = firstExecutableOnPath("tesseract", "tesseract.exe");
    if (onPath != null) {
      return onPath;
    }
    for (String candidate : TESSERACT_CANDIDATES) {
      if (Files.isExecutable(Path.of(candidate))) {
        return candidate;
      }
    }
    throw new IllegalStateException(
        "Tesseract OCR not found. Install it (e.g. winget install UB-Mannheim.TesseractOCR) or set "
            + "tesseract.executable in config.properties");
  }

  private static String firstExecutableOnPath(String... names) {
    String pathEnv = System.getenv("PATH");
    if (pathEnv == null || pathEnv.isBlank()) {
      return null;
    }
    for (String dir : pathEnv.split(java.io.File.pathSeparator)) {
      for (String name : names) {
        Path candidate = Path.of(dir, name);
        if (Files.isExecutable(candidate)) {
          return candidate.toString();
        }
      }
    }
    return null;
  }
}