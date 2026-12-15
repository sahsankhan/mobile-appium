package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.ReturnsRefundsLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosReturnsRefundsLocators implements ReturnsRefundsLocators {

  @Override
  public By returnPolicyBlock() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Return policy'");
  }

  @Override
  public By returnPolicyTitle() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Return'");
  }

  @Override
  public By returnPolicyLineItem() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Return within'");
  }

  @Override
  public By returnsTabInPurchaseHistory() {
    return AppiumBy.iOSNsPredicateString("label == 'RETURNS'");
  }

  @Override
  public By returnOrderSearch() {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeSearchField'");
  }

  @Override
  public By returnFilter() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Filter'");
  }

  @Override
  public By refundBuyerPackage() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Refund'");
  }

  @Override
  public By purchaseHistoryOrdersList() {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeTable'");
  }
}