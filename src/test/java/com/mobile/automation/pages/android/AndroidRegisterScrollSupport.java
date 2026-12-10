package com.mobile.automation.pages.android;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.WebElement;

/** Scrolls the Bynfor register form (nested ScrollView inside ViewPager). */
public final class AndroidRegisterScrollSupport {

  private static final String SCROLL_VIEW =
      "new UiScrollable(new UiSelector().className(\"android.widget.ScrollView\").instance(0))";

  private AndroidRegisterScrollSupport() {}

  public static void scrollIntoView(AppiumDriver driver, String resourceId) {
    driver.findElement(
        AppiumBy.androidUIAutomator(
            SCROLL_VIEW + ".scrollIntoView(new UiSelector().resourceId(\"" + resourceId + "\"));"));
  }

  public static void scrollDownOnePage(AppiumDriver driver) {
    driver.findElement(AppiumBy.androidUIAutomator(SCROLL_VIEW + ".scrollForward();"));
  }

  public static void scrollToBottom(AppiumDriver driver, int maxSwipes) {
    WebElement scrollable =
        driver.findElement(
            AppiumBy.androidUIAutomator(
                SCROLL_VIEW + ".scrollToEnd(" + Math.max(1, maxSwipes) + ");"));
    scrollable.isDisplayed();
  }
}