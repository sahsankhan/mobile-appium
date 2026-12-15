package com.mobile.automation.pages.common.locators;

import org.openqa.selenium.By;

public interface PhoneVerificationLocators {

  By phoneNumberField();

  By sendOtpButton();

  By otpInputField();

  By verifyOtpButton();

  By otpDialogCloseButton();

  /** Toast / inline error when phone is already linked to another account. */
  By duplicatePhoneMessage();
}