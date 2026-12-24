package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.AgeVerificationLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosAgeVerificationLocators implements AgeVerificationLocators {

  @Override
  public By dialogTitle() {
    return AppiumBy.iOSNsPredicateString("label == 'Age Verification'");
  }

  @Override
  public By yearSpinner() {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypePickerWheel'");
  }

  @Override
  public By confirmYesButton() {
    return AppiumBy.iOSNsPredicateString("label == 'Yes'");
  }

  @Override
  public By yearListOption(String year) {
    return AppiumBy.iOSNsPredicateString("label == '" + year.replace("'", "\\'") + "'");
  }
}