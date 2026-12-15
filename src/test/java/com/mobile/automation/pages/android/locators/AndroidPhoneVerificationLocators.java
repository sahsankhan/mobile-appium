package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.PhoneVerificationLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class AndroidPhoneVerificationLocators implements PhoneVerificationLocators {

  private static final String PKG = "com.bynfor.dev";

  @Override
  public By phoneNumberField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/edt_phone_no");
  }

  @Override
  public By sendOtpButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/btnVerification");
  }

  @Override
  public By otpInputField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/edtOTP");
  }

  @Override
  public By verifyOtpButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/btnConfirm");
  }

  @Override
  public By otpDialogCloseButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/ivClose");
  }

  @Override
  public By duplicatePhoneMessage() {
    return AppiumBy.androidUIAutomator(
        "new UiSelector().textMatches("
            + "\"(?i).*(another account|already on|already exists|use other phone|different phone).*\")");
  }
}