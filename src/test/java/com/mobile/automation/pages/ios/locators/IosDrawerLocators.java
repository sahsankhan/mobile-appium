package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.DrawerLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosDrawerLocators implements DrawerLocators {

  @Override
  public By drawerUserName() {
    return AppiumBy.iOSNsPredicateString(
        "name == 'Setting' OR name == 'Log Out' OR name == 'Marketplace Categories'");
  }

  @Override
  public By settingsEntry() {
    // FLAKY: Setting chip Button has no accessibility id. Do not use name==Setting — that
    // also matches the Settings nav title, whose sibling is Menu. icons-setting is unique.
    return AppiumBy.xpath(
        "//XCUIElementTypeImage[@name='icons-setting']/preceding-sibling::XCUIElementTypeButton");
  }

  @Override
  public By drawerCategoryList() {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeTable'");
  }

  @Override
  public By logOutRow() {
    // MCP: Log Out is XCUIElementTypeOther name/accessibility id "Log Out"; inner Button is absent.
    return AppiumBy.accessibilityId("Log Out");
  }

  @Override
  public By logOutLabel() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Log Out'");
  }

  @Override
  public By drawerCategoryTitle(String title) {
    String escaped = title.replace("'", "\\'");
    // Prefer StaticText; fall back to named Other/Button — XCUITest type varies by build.
    return AppiumBy.iOSNsPredicateString(
        "name == '"
            + escaped
            + "' AND (type == 'XCUIElementTypeStaticText' OR type == 'XCUIElementTypeOther' OR"
            + " type == 'XCUIElementTypeButton')");
  }

  @Override
  public By drawerExpandedItem(String label) {
    return AppiumBy.accessibilityId(label);
  }
}
