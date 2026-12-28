package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.PostRegistrationWelcomeLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosPostRegistrationWelcomeLocators implements PostRegistrationWelcomeLocators {

  @Override
  public By continueButtonResourceId() {
    return AppiumBy.iOSNsPredicateString(
        "name == 'Continue' AND type == 'XCUIElementTypeButton'");
  }

  @Override
  public By continueByVisibleText() {
    return AppiumBy.iOSNsPredicateString("label == 'Continue' OR name == 'Continue'");
  }

  @Override
  public By welcomeSuccessMessage() {
    return AppiumBy.accessibilityId("You have successfully created a Bynfor Account");
  }

  @Override
  public By welcomeTitle() {
    return AppiumBy.accessibilityId("Welcome");
  }

  @Override
  public By closeButton() {
    return AppiumBy.iOSNsPredicateString("label == 'Close' OR name == 'close'");
  }
}