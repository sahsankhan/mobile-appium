package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.IdentityVerificationLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class AndroidIdentityVerificationLocators implements IdentityVerificationLocators {

  private static final String PKG = "com.bynfor.dev";

  @Override
  public By dialogTitle() {
    return AppiumBy.androidUIAutomator("new UiSelector().text(\"Verify Your Identity\")");
  }

  @Override
  public By sendVerificationCodeButton() {
    return AppiumBy.androidUIAutomator(
        "new UiSelector().textMatches(\"(?i).*(send verification code|send code).*\")");
  }

  @Override
  public By passwordField() {
    return AppiumBy.androidUIAutomator(
        "new UiSelector().className(\"android.widget.EditText\").password(true)");
  }

  @Override
  public By otpField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/edtOTP");
  }

  @Override
  public By verifyOrContinueButton() {
    return AppiumBy.androidUIAutomator(
        "new UiSelector().textMatches(\"(?i).*(verify|continue|submit|confirm).*\")"
            + ".className(\"android.widget.Button\")");
  }

  @Override
  public By continueButton() {
    return AppiumBy.androidUIAutomator(
        "new UiSelector().text(\"Continue\").className(\"android.widget.Button\")");
  }

  @Override
  public By cancelButton() {
    return AppiumBy.androidUIAutomator("new UiSelector().text(\"Cancel\")");
  }
}