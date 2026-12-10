package com.mobile.automation.utils;

import com.mobile.automation.config.Platform;
import com.mobile.automation.config.TestConfig;
import io.appium.java_client.AppiumDriver;
import io.cucumber.java.Scenario;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Locale;
import org.openqa.selenium.OutputType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ScreenshotHelper {

  private static final Logger LOG = LoggerFactory.getLogger(ScreenshotHelper.class);

  public enum Mode {
    OFF,
    FAILURE,
    STEPS,
    ALL;

    static Mode fromConfig() {
      String raw = TestConfig.get("test.screenshot.mode", "steps").trim().toLowerCase(Locale.ROOT);
      return switch (raw) {
        case "off", "false", "0" -> OFF;
        case "failure", "fail" -> FAILURE;
        case "all" -> ALL;
        default -> STEPS;
      };
    }
  }

  private ScreenshotHelper() {}

  public static Mode mode() {
    return Mode.fromConfig();
  }

  /** Saves PNG under {@code target/screenshots/} and attaches to the Cucumber HTML report. */
  public static Path capture(AppiumDriver driver, Scenario scenario, String label) {
    if (driver == null) {
      return null;
    }
    byte[] png;
    try {
      png = driver.getScreenshotAs(OutputType.BYTES);
    } catch (Exception e) {
      LOG.warn("Screenshot failed ({}): {}", label, e.getMessage());
      return null;
    }
    String attachName = sanitizeLabel(label);
    scenario.attach(png, "image/png", attachName);
    Path file = writePng(attachName, png);
    if (file != null) {
      scenario.log("Screenshot: " + file);
      LOG.info("Screenshot saved: {}", file);
    }
    return file;
  }

  public static void attachOnFailure(AppiumDriver driver, Scenario scenario) {
    if (driver == null || !scenario.isFailed()) {
      return;
    }
    if (mode() == Mode.OFF) {
      return;
    }
    capture(driver, scenario, "failure-final");
  }

  private static Path writePng(String baseName, byte[] png) {
    Path dir = TestConfig.projectRoot().resolve("target").resolve("screenshots");
    try {
      Files.createDirectories(dir);
      String name =
          Platform.current().name().toLowerCase(Locale.ROOT)
              + "-"
              + baseName
              + "-"
              + Instant.now().toEpochMilli()
              + ".png";
      Path file = dir.resolve(name);
      Files.write(file, png);
      return file;
    } catch (IOException e) {
      LOG.warn("Could not write screenshot file: {}", e.getMessage());
      return null;
    }
  }

  private static String sanitizeLabel(String label) {
    if (label == null || label.isBlank()) {
      return "screen";
    }
    String safe = label.replaceAll("[^a-zA-Z0-9._-]+", "_");
    if (safe.length() > 96) {
      safe = safe.substring(0, 96);
    }
    return safe;
  }
}