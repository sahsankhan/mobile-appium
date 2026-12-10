package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.LogoutDialogLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosLogoutDialogLocators implements LogoutDialogLocators {

  @Override
  public By title() {
    return AppiumBy.iOSNsPredicateString("label == 'Log Out'");
  }

  @Override
  public By confirmYes() {
    return AppiumBy.iOSNsPredicateString("label == 'Yes'");
  }

  @Override
  public By confirmNo() {
    return AppiumBy.iOSNsPredicateString("label == 'NO'");
  }
}