package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.StoreInformationLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

/** Store Information — appium-mcp Dec 2026, iPhone 17 Simulator. */
public class IosStoreInformationLocators implements StoreInformationLocators {

  @Override
  public By storeNameField() {
    return AppiumBy.iOSNsPredicateString(
        "type == 'XCUIElementTypeTextField' AND (value == 'Store Name' OR placeholderValue == 'Store Name')");
  }

  @Override
  public By aboutStoreField() {
    return AppiumBy.accessibilityId("About The Store");
  }

  @Override
  public By storeEmailField() {
    return AppiumBy.accessibilityId("Email");
  }

  @Override
  public By storeLogoLabel() {
    return AppiumBy.accessibilityId("Store Name*");
  }

  @Override
  public By updateStorePictureButton() {
    // MCP: logo pencil is accessibility id "edit"; Choose Image then offers Camera / Library.
    return AppiumBy.accessibilityId("edit");
  }
}
