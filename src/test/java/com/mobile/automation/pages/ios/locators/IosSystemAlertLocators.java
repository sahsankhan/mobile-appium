package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.SystemAlertLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosSystemAlertLocators implements SystemAlertLocators {

  @Override
  public By alertMessage() {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeStaticText'");
  }

  @Override
  public By alertPositiveButton() {
    return AppiumBy.iOSNsPredicateString("label == 'OK'");
  }

  @Override
  public By alertNegativeButton() {
    return AppiumBy.iOSNsPredicateString("label == 'Cancel'");
  }
}