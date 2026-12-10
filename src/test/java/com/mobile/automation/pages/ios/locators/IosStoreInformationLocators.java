package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.StoreInformationLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosStoreInformationLocators implements StoreInformationLocators {

  @Override
  public By storeNameField() {
    // FLAKY: placeholder until iOS exploration
    return AppiumBy.iOSNsPredicateString("name == 'Store Name'");
  }

  @Override
  public By aboutStoreField() {
    return AppiumBy.iOSNsPredicateString("name == 'About Store'");
  }

  @Override
  public By storeEmailField() {
    return AppiumBy.iOSNsPredicateString("name == 'Email Address'");
  }

  @Override
  public By storeLogoLabel() {
    return AppiumBy.iOSNsPredicateString("label == 'Store Logo'");
  }

  @Override
  public By updateStorePictureButton() {
    return AppiumBy.iOSNsPredicateString("name CONTAINS 'ivUpdateStorePic'");
  }
}