package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.LogoutDialogLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosLogoutDialogLocators implements LogoutDialogLocators {

  @Override
  public By title() {
    return AppiumBy.accessibilityId("Are you sure you want to log out?");
  }

  @Override
  public By confirmYes() {
    return AppiumBy.accessibilityId("Okay");
  }

  @Override
  public By confirmNo() {
    return AppiumBy.accessibilityId("Cancel");
  }
}
