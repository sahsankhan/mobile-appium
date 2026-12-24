package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.RegisterLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

/**
 * iOS register — captured from Bynfor DEV.app (Create An Account screen).
 */
public class IosRegisterLocators implements RegisterLocators {

  @Override
  public By screenTitle() {
    return AppiumBy.accessibilityId("Create An Account");
  }

  @Override
  public By closeButton() {
    // Nav close is visible but enabled=false in XCUITest, so do not require clickable.
    return AppiumBy.iOSNsPredicateString("name == 'cancel icon' AND visible == 1");
  }

  @Override
  public By individualAccountTab() {
    return AppiumBy.accessibilityId("Individual Account");
  }

  @Override
  public By businessAccountTab() {
    return AppiumBy.accessibilityId("Business Official Account");
  }

  @Override
  public By preferredUsernameField() {
    return AppiumBy.iOSNsPredicateString(
        "type == 'XCUIElementTypeTextField' AND placeholderValue == 'Username (no spaces)'");
  }

  @Override
  public By emailField() {
    return AppiumBy.iOSNsPredicateString(
        "type == 'XCUIElementTypeTextField' AND placeholderValue == 'Email'");
  }

  @Override
  public By passwordField() {
    // Show-password (eyeclose) turns SecureTextField into TextField; keep both types.
    return AppiumBy.iOSNsPredicateString(
        "(type == 'XCUIElementTypeSecureTextField' OR type == 'XCUIElementTypeTextField')"
            + " AND placeholderValue == 'Password'");
  }

  @Override
  public By confirmPasswordField() {
    // Confirm has empty placeholder (unique vs username/email/captcha/password).
    return AppiumBy.iOSNsPredicateString(
        "(type == 'XCUIElementTypeSecureTextField' OR type == 'XCUIElementTypeTextField')"
            + " AND placeholderValue == ''");
  }

  @Override
  public By registerSubmitButton() {
    return AppiumBy.accessibilityId("REGISTER");
  }

  @Override
  public By termsAndConditionsCheckbox() {
    // Label opens Term and Conditions (Accept stays disabled until "down arrow").
    return AppiumBy.accessibilityId("I Agree with Term and Conditions.");
  }

  @Override
  public By captchaInputField() {
    return AppiumBy.iOSNsPredicateString(
        "type == 'XCUIElementTypeTextField' AND placeholderValue == 'Enter the above text'");
  }

  @Override
  public By captchaImageView() {
    return AppiumBy.accessibilityId("CAPTCHA image");
  }

  @Override
  public By captchaRefreshButton() {
    return AppiumBy.accessibilityId("Refresh CAPTCHA");
  }

  @Override
  public By snackbarMessage() {
    // FLAKY: no dedicated snackbar id on iOS; message text varies.
    return AppiumBy.iOSNsPredicateString(
        "type == 'XCUIElementTypeStaticText' AND (label CONTAINS[c] 'already' OR label CONTAINS[c] 'invalid')");
  }

  @Override
  public By emailFieldInlineError() {
    return snackbarMessage();
  }
}
