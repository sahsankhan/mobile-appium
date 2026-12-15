package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.PhoneVerificationLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosPhoneVerificationLocators implements PhoneVerificationLocators {

  @Override
  public By phoneNumberField() {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeTextField' AND label CONTAINS[c] 'phone'");
  }

  @Override
  public By sendOtpButton() {
    return AppiumBy.iOSNsPredicateString("label == 'Send OTP' OR label == 'Sent OTP'");
  }

  @Override
  public By otpInputField() {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeTextField' AND label == 'OTP'");
  }

  @Override
  public By verifyOtpButton() {
    return AppiumBy.iOSNsPredicateString("label == 'Verify'");
  }

  @Override
  public By otpDialogCloseButton() {
    return AppiumBy.accessibilityId("Close");
  }

  @Override
  public By duplicatePhoneMessage() {
    // FLAKY: toast / copy not confirmed on iOS — prefer accessibility id from devs when known
    return AppiumBy.iOSNsPredicateString(
        "label MATCHES[c] '.*(another account|already on|use other phone).*'");
  }
}