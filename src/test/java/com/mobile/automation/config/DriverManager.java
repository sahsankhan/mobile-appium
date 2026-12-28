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
    if (platform == Platform.IOS) {
      disableSimulatorPasswordAutofill();
    }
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
    } catch (RuntimeException first) {
      if (platform != Platform.ANDROID || !isAppStartTimeout(first)) {
        throw first;
      }
      try {
        URL server = new URL(TestConfig.appiumServerUrl());
        AndroidDriver retry = new AndroidDriver(server, androidOptions());
        retry.manage().timeouts().implicitlyWait(Duration.ZERO);
        retry.setSetting("waitForIdleTimeout", 0);
        DRIVER.set(retry);
      } catch (MalformedURLException e) {
        throw new IllegalStateException("Invalid Appium server URL", e);
      }
    }
  }

  private static boolean isAppStartTimeout(Throwable error) {
    String message = String.valueOf(error.getMessage());
    return message.contains("am start-activity") || message.contains("Cannot start the");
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
    options.setAdbExecTimeout(Duration.ofMillis(TestConfig.getInt("android.adb.exec.timeout.ms", 120000)));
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
    // Do not auto-accept (that takes Password AutoFill) and do not auto-dismiss
    // (that taps Cancel on the iOS logout alert "Are you sure you want to log out?").
    options.setAutoAcceptAlerts(false);
    options.setAutoDismissAlerts(false);
    // Official XCUITest toggle (iOS 16.4+ simulators). Java client 9.5 has no typed setter.
    options.setCapability("appium:autoFillPasswords", false);
    // Hardware keyboard hides the software overlay that covers CAPTCHA; WDA still types.
    options.setConnectHardwareKeyboard(true);
    options.setForceSimulatorSoftwareKeyboardPresence(false);
    options.setNoReset(TestConfig.getBoolean("no.reset", false));
    options.setFullReset(TestConfig.getBoolean("full.reset", false));
    options.setNewCommandTimeout(Duration.ofSeconds(TestConfig.getInt("element.timeout.seconds", 60)));
    options.setWdaLaunchTimeout(
        Duration.ofSeconds(TestConfig.getInt("ios.wda.launch.timeout.seconds", 240)));
    if (TestConfig.getBoolean("ios.wda.usePrebuilt", false)) {
      options.setUsePrebuiltWda(true);
    }
    String derived = TestConfig.get("ios.wda.derivedDataPath");
    if (!derived.isBlank()) {
      options.setDerivedDataPath(TestConfig.resolvePath(derived).toString());
    }
    return options;
  }

  /**
   * iOS Simulator Password AutoFill overwrites SecureTextFields and blocks register.
   * The Settings toggle is {@code restrictedBool.allowPasswordAutoFill} in these plists, not
   * {@code defaults write} on AdSheet/Passwords.
   */
  private static void disableSimulatorPasswordAutofill() {
    String udid = TestConfig.get("ios.udid");
    if (udid.isBlank()) {
      return;
    }
    String home = System.getProperty("user.home");
    String deviceData = home + "/Library/Developer/CoreSimulator/Devices/" + udid + "/data";
    String[] plists = {
      deviceData
          + "/Containers/Shared/SystemGroup/systemgroup.com.apple.configurationprofiles"
          + "/Library/ConfigurationProfiles/UserSettings.plist",
      deviceData + "/Library/UserConfigurationProfiles/EffectiveUserSettings.plist",
      deviceData
          + "/Library/UserConfigurationProfiles/PublicInfo/PublicEffectiveUserSettings.plist"
    };
    for (String plist : plists) {
      try {
        new ProcessBuilder(
                "plutil",
                "-replace",
                "restrictedBool.allowPasswordAutoFill.value",
                "-bool",
                "NO",
                plist)
            .redirectErrorStream(true)
            .start()
            .waitFor();
      } catch (Exception ignored) {
        // Best-effort; session also sets appium:autoFillPasswords=false
      }
    }
  }

  public static void stopDriver() {
    AppiumDriver driver = DRIVER.get();
    if (driver != null) {
      driver.quit();
      DRIVER.remove();
    }
  }
}