package com.mobile.automation.pages.common.locators;

import org.openqa.selenium.By;

public interface IdentityVerificationLocators {

  By dialogTitle();

  By sendVerificationCodeButton();

  By passwordField();

  By otpField();

  By verifyOrContinueButton();

  /** Primary action on the recovery dialog (Android label is often "Continue"). */
  By continueButton();

  By cancelButton();
}