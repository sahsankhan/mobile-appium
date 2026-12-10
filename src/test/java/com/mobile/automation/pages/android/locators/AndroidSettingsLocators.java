package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.SettingsLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class AndroidSettingsLocators implements SettingsLocators {

  @Override
  public By screenTitle() {
    // FLAKY: tier 5 — toolbar title only; list anchor preferred below.
    return AppiumBy.androidUIAutomator("new UiSelector().text(\"Setting\")");
  }

  @Override
  public By settingsList() {
    return AndroidLocatorSupport.resourceId("com.bynfor.dev:id/recyclerView");
  }
}