package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.ForgotCredentialsLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

/** iOS forgot flow — FLAKY until accessibility IDs exist. */
public class IosForgotCredentialsLocators implements ForgotCredentialsLocators {

  @Override
  public By chooserDialogTitle() {
    return flakyLabelContains("Forgot Username or Password");
  }

  @Override
  public By forgotUsernameOption() {
    return flakyLabelContains("Username");
  }

  @Override
  public By forgotPasswordOption() {
    return flakyLabelContains("Password");
  }

  @Override
  public By chooserContinueButton() {
    return flakyLabelContains("Continue");
  }

  @Override
  public By chooserCloseButton() {
    return flakyLabelContains("Close");
  }

  @Override
  public By resetEmailField() {
    return flakyLabelContains("Enter Email");
  }

  @Override
  public By resetSendButton() {
    return flakyLabelContains("Send");
  }

  @Override
  public By resetScreenCloseButton() {
    return flakyLabelContains("Cancel");
  }

  @Override
  public By resetScreenCancelButton() {
    return flakyLabelContains("Cancel");
  }

  @Override
  public By resetUsernameEmailOrUsernameOption() {
    return flakyLabelContains("Email or Username");
  }

  @Override
  public By resetUsernamePhoneOption() {
    return flakyLabelContains("Phone");
  }

  private static By flakyLabelContains(String text) {
    String escaped = text.replace("'", "\\'");
    return AppiumBy.iOSNsPredicateString(
        "label CONTAINS[c] '" + escaped + "' OR name CONTAINS[c] '" + escaped + "'");
  }
}