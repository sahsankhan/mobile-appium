package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.SettingsLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosSettingsLocators implements SettingsLocators {

  @Override
  public By screenTitle() {
    return AppiumBy.iOSNsPredicateString("label == 'Setting'");
  }

  @Override
  public By settingsList() {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeTable'");
  }
}