package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.config.TestConfig;
import com.mobile.automation.pages.common.locators.AppShellLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosAppShellLocators implements AppShellLocators {

  @Override
  public By readyStateAnchor() {
    String text = TestConfig.get("smoke.expect.text");
    if (text.isBlank()) {
      return AppiumBy.iOSNsPredicateString("label == \"__smoke_skip__\"");
    }
    String escaped = text.replace("'", "\\'");
    return AppiumBy.iOSNsPredicateString(
        "label CONTAINS[c] '" + escaped + "' OR name CONTAINS[c] '" + escaped + "'");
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