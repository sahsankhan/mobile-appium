package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.RegisterLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

/** Bynfor register screen (com.bynfor.dev) — appium-mcp, tier 1–2. */
public class AndroidRegisterLocators implements RegisterLocators {

  private static final String PKG = "com.bynfor.dev";

  @Override
  public By screenTitle() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/tvCreate");
  }

  @Override
  public By closeButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/ib_close");
  }

  @Override
  public By individualAccountTab() {
    return AppiumBy.accessibilityId("Individual account");
  }

  @Override
  public By businessAccountTab() {
    return AppiumBy.accessibilityId("Business entity account");
  }

  @Override
  public By preferredUsernameField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/et_prefer_username");
  }

  @Override
  public By emailField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/edt_Email");
  }

  @Override
  public By passwordField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/edt_password");
  }

  @Override
  public By confirmPasswordField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/edt_confirm_password");
  }

  @Override
  public By registerSubmitButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/btn_sign_up");
  }

  @Override
  public By termsAndConditionsCheckbox() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/checkbox_term_condition");
  }

  @Override
  public By captchaInputField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/edtCaptcha");
  }

  @Override
  public By captchaImageView() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/captchaView");
  }

  @Override
  public By captchaRefreshButton() {
    return AndroidLocatorSupport.accessibilityOrResourceId("Refresh captcha", PKG + ":id/btnRefreshCaptcha");
  }

  @Override
  public By snackbarMessage() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/snackbar_text");
  }

  @Override
  public By emailFieldInlineError() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/textinput_error");
  }
}