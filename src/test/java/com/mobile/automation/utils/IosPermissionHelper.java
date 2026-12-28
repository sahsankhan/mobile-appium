package com.mobile.automation.utils;

import com.mobile.automation.config.DriverManager;
import com.mobile.automation.config.Platform;
import com.mobile.automation.config.TestConfig;
import io.appium.java_client.ios.IOSDriver;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/**
 * iOS Simulator privacy grants/revokes for MOB-RR-135/136.
 *
 * <p>{@code mobile: setPermissions} is not implemented on this XCUITest driver; use {@code xcrun
 * simctl privacy} instead.
 */
public final class IosPermissionHelper {

  private IosPermissionHelper() {}

  public static void denyCamera() {
    setAccess("camera", false);
  }

  public static void grantCamera() {
    setAccess("camera", true);
  }

  public static void denyMicrophone() {
    setAccess("microphone", false);
  }

  public static void grantMicrophone() {
    setAccess("microphone", true);
  }

  private static void setAccess(String service, boolean grant) {
    if (TestConfig.getPlatform() != Platform.IOS) {
      return;
    }
    String udid = TestConfig.get("ios.udid");
    String bundle = TestConfig.get("ios.bundle.id");
    if (udid.isBlank() || bundle.isBlank()) {
      throw new IllegalStateException("ios.udid and ios.bundle.id are required for simctl privacy");
    }
    String action = grant ? "grant" : "revoke";
    ProcessBuilder builder =
        new ProcessBuilder("xcrun", "simctl", "privacy", udid, action, service, bundle);
    builder.redirectErrorStream(true);
    try {
      Process process = builder.start();
      String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
      if (!process.waitFor(20, TimeUnit.SECONDS)) {
        process.destroyForcibly();
        throw new IllegalStateException("simctl privacy timed out for " + service);
      }
      if (process.exitValue() != 0) {
        throw new IllegalStateException(
            "simctl privacy " + action + " " + service + " failed: " + output.trim());
      }
      IOSDriver ios = (IOSDriver) DriverManager.getDriver();
      ios.activateApp(bundle);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("simctl privacy interrupted for " + service, e);
    } catch (IOException e) {
      throw new IllegalStateException("simctl privacy failed for " + service, e);
    }
  }
}
