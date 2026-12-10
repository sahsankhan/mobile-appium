package com.mobile.automation.pages.android.locators;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

/** Builds Android locators following tier order: accessibility id → resource id. */
public final class AndroidLocatorSupport {

  private AndroidLocatorSupport() {}

  /**
   * Tier 1 if {@code contentDesc} is set; otherwise tier 2 {@code resourceId}.
   *
   * @param contentDesc Android content-desc / accessibility id (may be null or blank)
   * @param resourceId full resource id e.g. com.bynfor.dev:id/edt_Email
   */
  public static By accessibilityOrResourceId(String contentDesc, String resourceId) {
    if (contentDesc != null && !contentDesc.isBlank()) {
      return AppiumBy.accessibilityId(contentDesc);
    }
    return AppiumBy.id(resourceId);
  }

  /** Tier 2 — resource-id only (preferred over XPath/text when no content-desc). */
  public static By resourceId(String resourceId) {
    return AppiumBy.id(resourceId);
  }

  /** Tier 4 — UiAutomator; prefer resourceId + text over XPath. */
  public static By uiAutomator(String selector) {
    return AppiumBy.androidUIAutomator(selector);
  }
}