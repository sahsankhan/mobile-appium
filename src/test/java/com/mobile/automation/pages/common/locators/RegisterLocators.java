package com.mobile.automation.pages.common.locators;

import org.openqa.selenium.By;

/** Bynfor create-account (register) flow — platform-specific implementations. */
public interface RegisterLocators {

  By screenTitle();

  By closeButton();

  By individualAccountTab();

  By businessAccountTab();

  By preferredUsernameField();

  By emailField();

  By passwordField();

  By confirmPasswordField();

  By registerSubmitButton();

  By termsAndConditionsCheckbox();

  By captchaInputField();

  By captchaImageView();

  By captchaRefreshButton();

  By snackbarMessage();

  By emailFieldInlineError();
}