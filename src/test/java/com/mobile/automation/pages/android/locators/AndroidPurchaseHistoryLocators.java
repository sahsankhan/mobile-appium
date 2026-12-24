package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.PurchaseHistoryLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class AndroidPurchaseHistoryLocators implements PurchaseHistoryLocators {

  private static final String PKG = "com.bynfor.dev";

  @Override
  public By screenTitle() {
    return AppiumBy.androidUIAutomator("new UiSelector().text(\"Purchase History\")");
  }

  @Override
  public By statusTabStrip() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/tbltpurchase");
  }

  @Override
  public By statusTab(String label) {
    return AppiumBy.accessibilityId(label);
  }

  @Override
  public By ordersViewPager() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/vpgrPurchase");
  }

  @Override
  public By emptyStateMessage() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/tvUnpaid_no_data");
  }
}