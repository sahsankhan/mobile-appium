package com.mobile.automation.pages.android.locators;

import com.mobile.automation.config.TestConfig;
import com.mobile.automation.pages.common.locators.AppShellLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class AndroidAppShellLocators implements AppShellLocators {

  private static final String BYNFOR_EMAIL_FIELD = "com.bynfor.dev:id/edt_Email";

  @Override
  public By readyStateAnchor() {
    String resourceId = TestConfig.get("smoke.anchor.resource.id");
    if (!resourceId.isBlank()) {
      return AndroidLocatorSupport.resourceId(resourceId);
    }
    String text = TestConfig.get("smoke.expect.text");
    if (text.isBlank()) {
      return AndroidLocatorSupport.resourceId(BYNFOR_EMAIL_FIELD);
    }
    // FLAKY: tier 5 — visible text; prefer smoke.anchor.resource.id or accessibility id.
    return AppiumBy.androidUIAutomator("new UiSelector().textContains(\"" + escape(text) + "\")");
  }

  private static String escape(String value) {
    return value.replace("\\", "\\\\").replace("\"", "\\\"");
  }
}