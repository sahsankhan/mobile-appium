package com.mobile.automation.utils;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Dismisses Android ANR / "isn't responding" overlays that block locators. */
public final class BlockingDialogHelper {

  private static final Logger LOG = LoggerFactory.getLogger(BlockingDialogHelper.class);

  private static final By ANR_WAIT = AppiumBy.id("android:id/aerr_wait");
  private static final By ANR_WAIT_TEXT =
      AppiumBy.androidUIAutomator("new UiSelector().text(\"Wait\")");

  private BlockingDialogHelper() {}

  /**
   * Taps Wait on an ANR dialog so the app can continue (do not tap Close app). Cheap:
   * implicit wait is 0, so a missing overlay returns immediately.
   */
  public static void dismissAnrIfPresent(AppiumDriver driver) {
    if (driver == null) {
      return;
    }
    if (clickQuietly(driver, ANR_WAIT) || clickQuietly(driver, ANR_WAIT_TEXT)) {
      LOG.info("ANR overlay visible — tapping Wait");
    }
  }

  private static boolean clickQuietly(AppiumDriver driver, By locator) {
    try {
      var button = driver.findElement(locator);
      if (button.isDisplayed()) {
        button.click();
        return true;
      }
    } catch (Exception ignored) {
      // Overlay already gone or not this button
    }
    return false;
  }
}
