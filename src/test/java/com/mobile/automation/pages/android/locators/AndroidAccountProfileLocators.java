package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.AccountProfileLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class AndroidAccountProfileLocators implements AccountProfileLocators {

  private static final String PKG = "com.bynfor.dev";

  @Override
  public By usernameField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/txt_User_Name");
  }

  @Override
  public By screenTitle() {
    return AppiumBy.androidUIAutomator("new UiSelector().text(\"Account\")");
  }

  @Override
  public By phoneNumberField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/txt_Phone_Number");
  }

  @Override
  public By sendOtpButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/btnVerification");
  }

  @Override
  public By memberSinceLabel() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/txt_Member");
  }
}