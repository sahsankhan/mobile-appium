package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.config.TestConfig;
import com.mobile.automation.pages.android.locators.AndroidAppShellLocators;
import com.mobile.automation.pages.common.locators.AppShellLocators;
import com.mobile.automation.pages.ios.locators.IosAppShellLocators;
import io.appium.java_client.AppiumDriver;

import com.mobile.automation.utils.BlockingDialogHelper;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import java.time.Duration;

public class AppShellPage extends BasePage {

  private final Platform platform;
  private final AppShellLocators locators;

  public AppShellPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.platform = platform;
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidAppShellLocators();
          case IOS -> new IosAppShellLocators();
        };
  }

  /**
   * Wait through splash until login <em>or</em> signed-in home is visible. Relaunch while
   * authenticated never shows {@code edt_Email}.
   */
  public void waitForLaunch() {
    // Do not dump page source here — Moments walls make XCUITest hang until WDA times out.
    int splashWaitSec = TestConfig.getInt("smoke.wait.seconds", 90);
    if (platform == Platform.IOS) {
      WaitHelper.present(driver, locators.readyStateAnchor(), Duration.ofSeconds(splashWaitSec));
      dismissIosBlockingAlerts();
      return;
    }
    Duration timeout = Duration.ofSeconds(splashWaitSec);
    long deadline = System.currentTimeMillis() + timeout.toMillis();
    BlockingDialogHelper.dismissAnrIfPresent(driver);
    boolean ready =
        WaitHelper.waitForAnyVisible(
            driver,
            Duration.ofSeconds(Math.min(15, splashWaitSec)),
            locators.readyStateAnchor(),
            locators.signedInHomeAnchor(),
            locators.signedInHomeTab());
    while (!ready && System.currentTimeMillis() < deadline) {
      BlockingDialogHelper.dismissAnrIfPresent(driver);
      long remaining = Math.max(2_000, deadline - System.currentTimeMillis());
      ready =
          WaitHelper.waitForAnyVisible(
              driver,
              Duration.ofMillis(Math.min(remaining, 15_000)),
              locators.readyStateAnchor(),
              locators.signedInHomeAnchor(),
              locators.signedInHomeTab());
    }
    if (!ready) {
      throw new org.openqa.selenium.TimeoutException(
          "App did not reach login or signed-in home within " + splashWaitSec + "s");
    }
  }

  public void assertReadyState() {
    String expected = TestConfig.get("smoke.expect.text");
    if (expected.isBlank()) {
      return;
    }
    waitVisible(locators.readyStateAnchor());
  }

  /** After {@code simctl privacy} the process is often on SpringBoard, not Bynfor. */
  public void bringToForegroundAndWait() {
    if (platform == Platform.IOS) {
      String bundle = TestConfig.get("ios.bundle.id");
      ((IOSDriver) driver).activateApp(bundle);
    }
    waitForLaunch();
  }

  /** MOB-RR-129: kill process and cold-start the app package (session stays open). */
  public void terminateAndRelaunch() {
    switch (platform) {
      case ANDROID -> {
        String pkg = TestConfig.get("android.app.package");
        AndroidDriver android = (AndroidDriver) driver;
        android.terminateApp(pkg);
        android.activateApp(pkg);
      }
      case IOS -> {
        String bundle = TestConfig.get("ios.bundle.id");
        IOSDriver ios = (IOSDriver) driver;
        ios.terminateApp(bundle);
        ios.activateApp(bundle);
      }
    }
    waitForLaunch();
  }

  public void pressAndroidBack() {
    if (platform == Platform.ANDROID) {
      ((AndroidDriver) driver).pressKey(new io.appium.java_client.android.nativekey.KeyEvent(
          io.appium.java_client.android.nativekey.AndroidKey.BACK));
    }
  }

  public void sendAppToBackgroundForSeconds(int seconds) {
    Duration duration = Duration.ofSeconds(Math.max(1, seconds));
    switch (platform) {
      case ANDROID -> ((AndroidDriver) driver).runAppInBackground(duration);
      case IOS -> ((IOSDriver) driver).runAppInBackground(duration);
    }
  }
}