package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.PostRegistrationWelcomeLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

/** Welcome dialog after first registration — APK + UiAutomator fallbacks. */
public class AndroidPostRegistrationWelcomeLocators implements PostRegistrationWelcomeLocators {

  private static final String PKG = "com.bynfor.dev";

  @Override
  public By continueButtonResourceId() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/btn_continue");
  }

  @Override
  public By continueByVisibleText() {
    // FLAKY: tier 5 — welcome sheet Continue is usually text-only in dev build.
    return AppiumBy.androidUIAutomator(
        "new UiSelector().packageName(\"" + PKG + "\").text(\"Continue\")");
  }

  @Override
  public By welcomeSuccessMessage() {
    return AppiumBy.androidUIAutomator(
        "new UiSelector().packageName(\""
            + PKG
            + "\").textContains(\"successfully created\")");
  }

  @Override
  public By welcomeTitle() {
    return AppiumBy.androidUIAutomator(
        "new UiSelector().packageName(\"" + PKG + "\").text(\"Welcome\")");
  }

  @Override
  public By closeButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/ib_close");
  }
}