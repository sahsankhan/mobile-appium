package com.mobile.automation.config;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

public final class DriverManager {

  private static final ThreadLocal<AppiumDriver> DRIVER = new ThreadLocal<>();

  private DriverManager() {}

  public static AppiumDriver getDriver() {
    AppiumDriver driver = DRIVER.get();
    if (driver == null) {
      throw new IllegalStateException("Appium driver is not started. Check @Before hooks.");
    }
    return driver;
  }

  public static AppiumDriver getDriverOrNull() {
    return DRIVER.get();
  }

  public static void startDriver() {
    if (DRIVER.get() != null) {
      return;
    }
    Platform platform = TestConfig.getPlatform();
    try {
      URL server = new URL(TestConfig.appiumServerUrl());
      AppiumDriver driver =
          switch (platform) {
            case ANDROID -> new AndroidDriver(server, androidOptions());
            case IOS -> new IOSDriver(server, iosOptions());
          };
      driver.manage().timeouts().implicitlyWait(Duration.ZERO);
      if (driver instanceof AndroidDriver android) {
        android.setSetting("waitForIdleTimeout", 0);
      }
      DRIVER.set(driver);
    } catch (MalformedURLException e) {
      throw new IllegalStateException("Invalid Appium server URL", e);
    }
  }

  private static UiAutomator2Options androidOptions() {
    UiAutomator2Options options = new UiAutomator2Options();
    options.setPlatformName("Android");
    options.setAutomationName("UiAutomator2");
    options.setApp(TestConfig.resolvePath(TestConfig.get("android.app.path")).toString());
    options.setAppPackage(TestConfig.get("android.app.package"));
    String activity = TestConfig.get("android.app.activity");
    if (!activity.isBlank()) {
      options.setAppActivity(activity);
    }
    String udid = TestConfig.get("android.udid");
    if (!udid.isBlank()) {
      options.setUdid(udid);
    }
    options.setAutoGrantPermissions(TestConfig.getBoolean("auto.grant.permissions", true));
    options.setNoReset(TestConfig.getBoolean("no.reset", false));
    options.setFullReset(TestConfig.getBoolean("full.reset", false));
    options.setNewCommandTimeout(Duration.ofSeconds(TestConfig.getInt("appium.command.timeout.seconds", 180)));
    options.setDisableWindowAnimation(true);
    return options;
  }

  private static XCUITestOptions iosOptions() {
    XCUITestOptions options = new XCUITestOptions();
    options.setPlatformName("iOS");
    options.setAutomationName("XCUITest");
    String appPath = TestConfig.get("ios.app.path");
    if (!appPath.isBlank()) {
      options.setApp(TestConfig.resolvePath(appPath).toString());
    }
    options.setBundleId(TestConfig.get("ios.bundle.id"));
    String udid = TestConfig.get("ios.udid");
    if (!udid.isBlank()) {
      options.setUdid(udid);
    }
    String deviceName = TestConfig.get("ios.device.name");
    if (!deviceName.isBlank()) {
      options.setDeviceName(deviceName);
    }
    String version = TestConfig.get("ios.platform.version");
    if (!version.isBlank()) {
      options.setPlatformVersion(version);
    }
    options.setAutoAcceptAlerts(true);
    options.setNoReset(TestConfig.getBoolean("no.reset", false));
    options.setFullReset(TestConfig.getBoolean("full.reset", false));
    options.setNewCommandTimeout(Duration.ofSeconds(TestConfig.getInt("element.timeout.seconds", 60)));
    return options;
  }

  public static void stopDriver() {
    AppiumDriver driver = DRIVER.get();
    if (driver != null) {
      driver.quit();
      DRIVER.remove();
    }
  }
}