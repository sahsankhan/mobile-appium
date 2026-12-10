package com.mobile.automation.pages.common.locators;

import org.openqa.selenium.By;

/** Forgot username/password chooser dialog and reset screens. */
public interface ForgotCredentialsLocators {

  By chooserDialogTitle();

  By forgotUsernameOption();

  By forgotPasswordOption();

  By chooserContinueButton();

  By chooserCloseButton();

  By resetEmailField();

  By resetSendButton();

  By resetScreenCloseButton();

  By resetScreenCancelButton();

  By resetUsernameEmailOrUsernameOption();

  By resetUsernamePhoneOption();
}