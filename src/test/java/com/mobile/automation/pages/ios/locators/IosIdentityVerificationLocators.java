package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.IdentityVerificationLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosIdentityVerificationLocators implements IdentityVerificationLocators {

  @Override
  public By dialogTitle() {
    return AppiumBy.iOSNsPredicateString("label == 'Verify Your Identity'");
  }

  @Override
  public By sendVerificationCodeButton() {
    return AppiumBy.iOSNsPredicateString("label MATCHES[c] '.*send verification code.*'");
  }

  @Override
  public By passwordField() {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeSecureTextField'");
  }

  @Override
  public By otpField() {
    return AppiumBy.iOSNsPredicateString("label == 'OTP'");
  }

  @Override
  public By verifyOrContinueButton() {
    return AppiumBy.iOSNsPredicateString("label MATCHES[c] '.*(verify|continue|confirm).*'");
  }

  @Override
  public By continueButton() {
    return AppiumBy.iOSNsPredicateString("label == 'Continue'");
  }

  @Override
  public By cancelButton() {
    return AppiumBy.iOSNsPredicateString("label == 'Cancel'");
  }
}