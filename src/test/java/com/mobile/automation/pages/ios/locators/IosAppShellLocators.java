package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.AppShellLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosAppShellLocators implements AppShellLocators {

  @Override
  public By readyStateAnchor() {
    // Login after a clean install, or Home if the simulator still has a session.
    return AppiumBy.iOSNsPredicateString(
        "(name == 'Login' AND type == 'XCUIElementTypeButton') OR "
            + "(name == 'Home' AND type == 'XCUIElementTypeButton') OR "
            + "name == 'Menu' OR "
            + "placeholderValue CONTAINS[c] 'Search Any'");
  }

  @Override
  public By signedInHomeAnchor() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Search'");
  }

  @Override
  public By signedInHomeTab() {
    return AppiumBy.iOSNsPredicateString("label == 'Home'");
  }
}
