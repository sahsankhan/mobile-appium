package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.LoginLocators;
import org.openqa.selenium.By;

/**
 * Bynfor login (com.bynfor.dev) — discovered via appium-mcp.
 *
 * <p>Tier 2 resource IDs: controls have no content-desc in dev build. Not XPath.
 */
public class AndroidLoginLocators implements LoginLocators {

  private static final String PKG = "com.bynfor.dev";

  @Override
  public By emailField() {
    return AndroidLocatorSupport.accessibilityOrResourceId(null, PKG + ":id/edt_Email");
  }

  @Override
  public By passwordField() {
    return AndroidLocatorSupport.accessibilityOrResourceId(null, PKG + ":id/edt_password");
  }

  @Override
  public By signInButton() {
    return AndroidLocatorSupport.accessibilityOrResourceId(null, PKG + ":id/btn_sign_in");
  }

  @Override
  public By forgotCredentialsLink() {
    return AndroidLocatorSupport.accessibilityOrResourceId(null, PKG + ":id/txt_Forget");
  }

  @Override
  public By registerLink() {
    return AndroidLocatorSupport.accessibilityOrResourceId(null, PKG + ":id/btn_sign_up");
  }
}