package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.ReferralsPartnershipLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class AndroidReferralsPartnershipLocators implements ReferralsPartnershipLocators {

  private static final String PKG = "com.bynfor.dev";

  @Override
  public By partnershipHubPager() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/viewBecomePartner");
  }

  @Override
  public By partnershipTabStrip() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/tblBecomePartner");
  }

  @Override
  public By referenceRecordTab() {
    return AppiumBy.accessibilityId("Reference Record");
  }

  @Override
  public By partnershipHistoryTab() {
    return AppiumBy.accessibilityId("History");
  }

  @Override
  public By becomePartnerApplicationTab() {
    return AppiumBy.accessibilityId("Become a Partner");
  }

  @Override
  public By referenceFilterSpinner() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/spReferenceFilter");
  }

  @Override
  public By referenceEmptyStateMessage() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/tvCancel_reffer_no_data");
  }

  @Override
  public By visibleToolbarTitle(String title) {
    return AndroidLocatorSupport.uiAutomator(
        "new UiSelector().textContains(\"" + escape(title) + "\")");
  }

  @Override
  public By visibleScreenText(String text) {
    return AndroidLocatorSupport.uiAutomator(
        "new UiSelector().textContains(\"" + escape(text) + "\")");
  }

  private static String escape(String value) {
    return value.replace("\\", "\\\\").replace("\"", "\\\"");
  }
}