package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.AccountProfileLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosAccountProfileLocators implements AccountProfileLocators {

  @Override
  public By usernameField() {
    // Live Account form: TextField placeholder Username holds the signed-in handle.
    return AppiumBy.iOSNsPredicateString(
        "type == 'XCUIElementTypeTextField' AND placeholderValue == 'Username'");
  }

  @Override
  public By screenTitle() {
    return AppiumBy.iOSNsPredicateString(
        "type == 'XCUIElementTypeNavigationBar' AND name == 'Account'");
  }

  @Override
  public By phoneNumberField() {
    return AppiumBy.iOSNsPredicateString(
        "type == 'XCUIElementTypeTextField' AND placeholderValue == 'Phone'");
  }

  @Override
  public By sendOtpButton() {
    return AppiumBy.iOSNsPredicateString(
        "label == 'Send OTP' OR name == 'Send OTP' OR label == 'Receive Text Message'");
  }

  @Override
  public By memberSinceLabel() {
    return AppiumBy.accessibilityId("Profile Avatar");
  }
}