package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.LogoutDialogLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class AndroidLogoutDialogLocators implements LogoutDialogLocators {

  @Override
  public By title() {
    return AppiumBy.androidUIAutomator("new UiSelector().text(\"Log Out\")");
  }

  @Override
  public By confirmYes() {
    return AppiumBy.androidUIAutomator("new UiSelector().text(\"Yes\")");
  }

  @Override
  public By confirmNo() {
    return AppiumBy.androidUIAutomator("new UiSelector().text(\"NO\")");
  }
}