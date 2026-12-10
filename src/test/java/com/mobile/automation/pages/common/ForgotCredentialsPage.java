package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidForgotCredentialsLocators;
import com.mobile.automation.pages.common.locators.ForgotCredentialsLocators;
import com.mobile.automation.pages.ios.locators.IosForgotCredentialsLocators;
import io.appium.java_client.AppiumDriver;

public class ForgotCredentialsPage extends BasePage {

  private final ForgotCredentialsLocators locators;

  public ForgotCredentialsPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidForgotCredentialsLocators();
          case IOS -> new IosForgotCredentialsLocators();
        };
  }

  public void waitForForgotChooserDialog() {
    waitVisible(locators.chooserDialogTitle());
    waitVisible(locators.forgotUsernameOption());
    waitVisible(locators.chooserContinueButton());
  }

  public void selectForgotUsername() {
    tap(locators.forgotUsernameOption());
  }

  public void selectForgotPassword() {
    tap(locators.forgotPasswordOption());
  }

  public void tapContinue() {
    tap(locators.chooserContinueButton());
  }

  public void closeChooser() {
    tap(locators.chooserCloseButton());
  }

  public void waitForResetUsernameScreen() {
    waitVisible(locators.resetSendButton());
    waitVisible(locators.resetEmailField());
  }

  public void enterResetEmail(String email) {
    type(locators.resetEmailField(), email);
    dismissKeyboardIfPresent();
  }

  public void closeResetScreen() {
    if (isVisible(locators.resetScreenCloseButton())) {
      tap(locators.resetScreenCloseButton());
    } else {
      tap(locators.resetScreenCancelButton());
    }
  }

  public void waitForPasswordResetScreen() {
    waitForResetUsernameScreen();
  }

  public void selectResetDeliveryByPhone() {
    tap(locators.resetUsernamePhoneOption());
  }

  public void assertPhoneResetOptionVisible() {
    waitVisible(locators.resetUsernamePhoneOption());
  }

  public void assertForgottenPasswordResetScreen() {
    waitVisible(locators.resetSendButton());
  }
}