package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.PurchaseHistoryLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosPurchaseHistoryLocators implements PurchaseHistoryLocators {

  @Override
  public By screenTitle() {
    return AppiumBy.iOSNsPredicateString("label == 'Purchase History'");
  }

  @Override
  public By statusTabStrip() {
    // FLAKY:
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeScrollView'");
  }

  @Override
  public By statusTab(String label) {
    return AppiumBy.iOSNsPredicateString("label == '" + label.replace("'", "\\'") + "'");
  }

  @Override
  public By ordersViewPager() {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeScrollView'");
  }

  @Override
  public By emptyStateMessage() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'No data'");
  }
}