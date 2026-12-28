package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.DrawerLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosDrawerLocators implements DrawerLocators {

  @Override
  public By drawerUserName() {
    return AppiumBy.iOSNsPredicateString("name CONTAINS 'UserName'");
  }

  @Override
  public By settingsEntry() {
    return AppiumBy.iOSNsPredicateString("label == 'Setting'");
  }

  @Override
  public By drawerCategoryList() {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeTable'");
  }

  @Override
  public By logOutRow() {
    return AppiumBy.iOSNsPredicateString("label == 'Log Out'");
  }

  @Override
  public By logOutLabel() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Log Out'");
  }

  @Override
  public By drawerCategoryTitle(String title) {
    // FLAKY: label text until iOS ids confirmed
    return AppiumBy.iOSNsPredicateString("label == '" + title.replace("'", "\\'") + "'");
  }

  @Override
  public By drawerExpandedItem(String label) {
    return AppiumBy.iOSNsPredicateString("label == '" + label.replace("'", "\\'") + "'");
  }
}