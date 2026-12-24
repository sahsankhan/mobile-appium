package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.ForgotCredentialsLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

/**
 * iOS forgot username/password — captured from Bynfor DEV.app chooser + reset screens.
 */
public class IosForgotCredentialsLocators implements ForgotCredentialsLocators {

  @Override
  public By chooserDialogTitle() {
    return AppiumBy.iOSNsPredicateString(
        "name == 'Forgot Username or Password?' AND visible == 1");
  }

  @Override
  public By forgotUsernameOption() {
    // FLAKY: two identical radio buttons; first is Username.
    return AppiumBy.iOSClassChain("**/XCUIElementTypeButton[`name == 'icon unselect radio'`][1]");
  }

  @Override
  public By forgotPasswordOption() {
    // FLAKY: two identical radio buttons; second is Password.
    return AppiumBy.iOSClassChain("**/XCUIElementTypeButton[`name == 'icon unselect radio'`][2]");
  }

  @Override
  public By chooserContinueButton() {
    return AppiumBy.accessibilityId("CONTINUE");
  }

  @Override
  public By chooserCloseButton() {
    return AppiumBy.accessibilityId("CLOSE");
  }

  @Override
  public By resetEmailField() {
    return AppiumBy.iOSNsPredicateString(
        "type == 'XCUIElementTypeTextField' AND (placeholderValue == 'Enter Email' OR placeholderValue == 'Enter Username / Email')");
  }

  @Override
  public By resetSendButton() {
    return AppiumBy.iOSNsPredicateString("name == 'CONTINUE' OR name == 'Continue'");
  }

  @Override
  public By resetScreenCloseButton() {
    return AppiumBy.accessibilityId("cancel icon");
  }

  @Override
  public By resetScreenCancelButton() {
    return AppiumBy.accessibilityId("Cancel");
  }

  @Override
  public By resetUsernameEmailOrUsernameOption() {
    return AppiumBy.accessibilityId("Email");
  }

  @Override
  public By resetUsernamePhoneOption() {
    return AppiumBy.accessibilityId("Phone");
  }
}
