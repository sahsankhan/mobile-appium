package com.mobile.automation.utils;

import com.mobile.automation.config.TestConfig;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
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

  private static final int MIN_LEN = 6;
  private static final int MAX_LEN = 10;

  private CaptchaOcrReader() {}

  public static String readPngBytes(byte[] pngBytes) {
    try {
      Path original = Files.createTempFile("bynfor-captcha-", ".png");
      Path prepared = Files.createTempFile("bynfor-captcha-prep-", ".png");
      Files.write(original, pngBytes);
      try {
        String raw = runTesseract(original, "7").replaceAll("\\s+", "");
        writePreprocessed(pngBytes, prepared);
        dumpDebugCopy(prepared);
        String cleaned = runTesseract(prepared, "8").replaceAll("\\s+", "");
        String segmented = runPythonSegment(original);
        String ddddRaw = runDdddOcr(original);
        String ddddPrep = runDdddOcr(prepared);
        String chosen = chooseCaptcha(raw, cleaned, segmented, ddddRaw, ddddPrep);
        LOG.info(
            "CAPTCHA OCR chosen='{}' raw='{}' preprocessed='{}' segmented='{}' ddddRaw='{}' ddddPrep='{}'",
            chosen,
            raw,
            cleaned,
            segmented,
            ddddRaw,
            ddddPrep);
        return chosen;
      } finally {
        Files.deleteIfExists(original);
        Files.deleteIfExists(prepared);
      }
    } catch (IOException e) {
      throw new IllegalStateException("Failed to run OCR on captcha image", e);
    }
  }

  static String chooseCaptcha(String raw, String cleaned) {
    return chooseCaptcha(raw, cleaned, "", "", "");
  }

  static String chooseCaptcha(String raw, String cleaned, String segmented) {
    return chooseCaptcha(raw, cleaned, segmented, "", "");
  }

  static String chooseCaptcha(
      String raw, String cleaned, String segmented, String ddddRaw, String ddddPrep) {
    String[] ordered = {segmented, raw, cleaned, ddddPrep, ddddRaw};
    String agreed = firstAgreedIgnoreCase(ordered);
    if (agreed != null) {
      return agreed;
    }
    if (isValidLength(segmented)) {
      return segmented;
    }
    if (isValidLength(ddddPrep)) {
      return ddddPrep;
    }
    if (isValidLength(cleaned)) {
      return cleaned;
    }
    if (isValidLength(raw)) {
      return raw;
    }
    return raw == null || raw.isBlank() ? nullToEmpty(cleaned) : raw;
  }

  /** Prefer the first valid reading whose letters match another engine, ignoring case. */
  private static String firstAgreedIgnoreCase(String[] ordered) {
    for (int i = 0; i < ordered.length; i++) {
      if (!isValidLength(ordered[i])) {
        continue;
      }
      for (int j = 0; j < ordered.length; j++) {
        if (i == j || !isValidLength(ordered[j])) {
          continue;
        }
        if (ordered[i].equalsIgnoreCase(ordered[j])) {
          return ordered[i];
        }
      }
    }
    return null;
  }

  private static String runPythonSegment(Path input) {
    return runPythonScript("scripts/segment-captcha.py", input, firstExecutableOnPath("python3", "python"));
  }

  private static String runDdddOcr(Path input) {
    String python = pythonWithDdddOcr();
    return runPythonScript("scripts/dddd-captcha.py", input, python);
  }

  private static String pythonWithDdddOcr() {
    for (String candidate :
        new String[] {
          "/usr/bin/python3", firstExecutableOnPath("python3", "python")
        }) {
      if (candidate == null || candidate.isBlank() || !Files.isExecutable(Path.of(candidate))) {
        continue;
      }
      try {
        Process process =
            new ProcessBuilder(candidate, "-c", "import ddddocr").redirectErrorStream(true).start();
        process.getInputStream().readAllBytes();
        if (process.waitFor() == 0) {
          return candidate;
        }
      } catch (Exception ignored) {
        // Try the next interpreter
      }
    }
    return null;
  }

  private static String runPythonScript(String scriptPath, Path input, String python) {
    Path script = Path.of(scriptPath);
    if (python == null || !Files.isRegularFile(script)) {
      return "";
    }
    try {
      ProcessBuilder builder =
          new ProcessBuilder(python, script.toAbsolutePath().toString(), input.toString());
      builder.redirectErrorStream(true);
      Process process = builder.start();
      String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
      int exit = process.waitFor();
      if (exit != 0) {
        LOG.warn("CAPTCHA helper {} exited {}: {}", scriptPath, exit, output.trim());
        return "";
      }
      String[] lines = output.trim().split("\\R");
      return lines[lines.length - 1].replaceAll("\\s+", "");
    } catch (Exception e) {
      LOG.warn("Python CAPTCHA helper {} skipped: {}", scriptPath, e.getMessage());
      return "";
    }
  }

  private static boolean runPythonPreprocess(Path input, Path output) {
    String python = firstExecutableOnPath("python3", "python");
    Path script = Path.of("scripts", "preprocess-captcha.py");
    if (python == null || !Files.isRegularFile(script)) {
      return false;
    }
    try {
      ProcessBuilder builder =
          new ProcessBuilder(python, script.toAbsolutePath().toString(), input.toString(), output.toString());
      builder.redirectErrorStream(true);
      Process process = builder.start();
      process.getInputStream().readAllBytes();
      int exit = process.waitFor();
      return exit == 0 && Files.isRegularFile(output) && Files.size(output) > 0;
    } catch (Exception e) {
      LOG.warn("Python CAPTCHA preprocess skipped: {}", e.getMessage());
      return false;
    }
  }

  private static void dumpDebugCopy(Path prepared) {
    try {
      Path dir = Path.of("target", "screenshots");
      Files.createDirectories(dir);
      Files.copy(prepared, dir.resolve("captcha-ocr-prep.png"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    } catch (IOException ignored) {
      // Debug dump is optional
    }
  }

  private static boolean isValidLength(String code) {
    return code != null && code.length() >= MIN_LEN && code.length() <= MAX_LEN;
  }

  private static String nullToEmpty(String value) {
    return value == null ? "" : value;
  }

  /**
   * Scale, threshold, then a 3x3 close so strike-through lines drop out of iOS CAPTCHA images.
   * Matches the offline fixture {@code ios-captcha-kjd78LQ.png}.
   */
  private static void writePreprocessed(byte[] pngBytes, Path dest) throws IOException {
    Path original = Files.createTempFile("bynfor-captcha-src-", ".png");
    try {
      Files.write(original, pngBytes);
      if (runPythonPreprocess(original, dest)) {
        return;
      }
    } finally {
      Files.deleteIfExists(original);
    }
    BufferedImage src = ImageIO.read(new ByteArrayInputStream(pngBytes));
    if (src == null) {
      Files.write(dest, pngBytes);
      return;
    }
    BufferedImage gray = toGray(src);
    BufferedImage scaled = scale(gray, 4);
    BufferedImage binary = threshold(scaled, 110);
    BufferedImage closed = maxFilter(minFilter(binary, 3), 3);
    ImageIO.write(closed, "png", dest.toFile());
  }

  private static BufferedImage toGray(BufferedImage src) {
    BufferedImage gray =
        new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
    for (int y = 0; y < src.getHeight(); y++) {
      for (int x = 0; x < src.getWidth(); x++) {
        int rgb = src.getRGB(x, y);
        int r = (rgb >> 16) & 0xff;
        int g = (rgb >> 8) & 0xff;
        int b = rgb & 0xff;
        int value = (int) Math.round(0.299 * r + 0.587 * g + 0.114 * b);
        gray.getRaster().setSample(x, y, 0, value);
      }
    }
    return gray;
  }

  /** Lanczos-3 upscale so thin italic CAPTCHA strokes stay separable from strike lines. */
  private static BufferedImage scale(BufferedImage src, int factor) {
    int w = Math.max(1, src.getWidth() * factor);
    int h = Math.max(1, src.getHeight() * factor);
    BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_BYTE_GRAY);
    double scaleX = src.getWidth() / (double) w;
    double scaleY = src.getHeight() / (double) h;
    for (int y = 0; y < h; y++) {
      double srcY = (y + 0.5) * scaleY - 0.5;
      for (int x = 0; x < w; x++) {
        double srcX = (x + 0.5) * scaleX - 0.5;
        out.getRaster().setSample(x, y, 0, lanczosSample(src, srcX, srcY));
      }
    }
    return out;
  }

  private static int lanczosSample(BufferedImage src, double srcX, double srcY) {
    int radius = 3;
    double sum = 0;
    double weightSum = 0;
    int x0 = (int) Math.floor(srcX) - radius + 1;
    int y0 = (int) Math.floor(srcY) - radius + 1;
    for (int y = y0; y < y0 + radius * 2; y++) {
      double wy = lanczos(srcY - y, radius);
      if (wy == 0) {
        continue;
      }
      int yy = Math.max(0, Math.min(src.getHeight() - 1, y));
      for (int x = x0; x < x0 + radius * 2; x++) {
        double wx = lanczos(srcX - x, radius);
        if (wx == 0) {
          continue;
        }
        int xx = Math.max(0, Math.min(src.getWidth() - 1, x));
        double weight = wx * wy;
        sum += src.getRaster().getSample(xx, yy, 0) * weight;
        weightSum += weight;
      }
    }
    if (weightSum == 0) {
      return 255;
    }
    int value = (int) Math.round(sum / weightSum);
    return Math.max(0, Math.min(255, value));
  }

  private static double lanczos(double x, int radius) {
    x = Math.abs(x);
    if (x < 1e-9) {
      return 1;
    }
    if (x >= radius) {
      return 0;
    }
    double pix = Math.PI * x;
    return (Math.sin(pix) / pix) * (Math.sin(pix / radius) / (pix / radius));
  }

  private static BufferedImage threshold(BufferedImage src, int cutoff) {
    BufferedImage out =
        new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
    for (int y = 0; y < src.getHeight(); y++) {
      for (int x = 0; x < src.getWidth(); x++) {
        int value = src.getRaster().getSample(x, y, 0);
        out.getRaster().setSample(x, y, 0, value < cutoff ? 0 : 255);
      }
    }
    return out;
  }

  private static BufferedImage minFilter(BufferedImage src, int size) {
    return neighborhood(src, size, true);
  }

  private static BufferedImage maxFilter(BufferedImage src, int size) {
    return neighborhood(src, size, false);
  }

  private static BufferedImage neighborhood(BufferedImage src, int size, boolean min) {
    int radius = size / 2;
    BufferedImage out =
        new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
    for (int y = 0; y < src.getHeight(); y++) {
      for (int x = 0; x < src.getWidth(); x++) {
        int best = min ? 255 : 0;
        for (int dy = -radius; dy <= radius; dy++) {
          int yy = y + dy;
          if (yy < 0 || yy >= src.getHeight()) {
            continue;
          }
          for (int dx = -radius; dx <= radius; dx++) {
            int xx = x + dx;
            if (xx < 0 || xx >= src.getWidth()) {
              continue;
            }
            int value = src.getRaster().getSample(xx, yy, 0);
            best = min ? Math.min(best, value) : Math.max(best, value);
          }
        }
        out.getRaster().setSample(x, y, 0, best);
      }
    }
    return out;
  }

  private static String runTesseract(Path image, String psm) throws IOException {
    String executable = resolveTesseractExecutable();
    ProcessBuilder builder =
        new ProcessBuilder(
            executable,
            image.toAbsolutePath().toString(),
            "stdout",
            "-l",
            "eng",
            "--psm",
            psm,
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
    LOG.info("CAPTCHA OCR psm {} result: {}", psm, text);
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
