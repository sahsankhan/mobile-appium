package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.ForgotCredentialsLocators;
import org.openqa.selenium.By;

/** Bynfor forgot credentials — appium-mcp, tier 2 resource IDs. */
public class AndroidForgotCredentialsLocators implements ForgotCredentialsLocators {

  private static final String PKG = "com.bynfor.dev";

  @Override
  public By chooserDialogTitle() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/txt_cancellation");
  }

  @Override
  public By forgotUsernameOption() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/rbUserName");
  }

  @Override
  public By forgotPasswordOption() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/rbPassword");
  }

  @Override
  public By chooserContinueButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/txt_continue");
  }

  @Override
  public By chooserCloseButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/txt_cancel");
  }

  @Override
  public By resetEmailField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/edt_Email");
  }

  @Override
  public By resetSendButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/btn_forgot_submit");
  }

  @Override
  public By resetScreenCloseButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/ib_close");
  }

  @Override
  public By resetScreenCancelButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/btn_cancel");
  }

  @Override
  public By resetUsernameEmailOrUsernameOption() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/rbUserName");
  }

  @Override
  public By resetUsernamePhoneOption() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/rbPhone");
  }
}