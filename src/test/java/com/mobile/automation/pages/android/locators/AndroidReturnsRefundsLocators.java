package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.ReturnsRefundsLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class AndroidReturnsRefundsLocators implements ReturnsRefundsLocators {

  private static final String PKG = "com.bynfor.dev";

  @Override
  public By returnPolicyBlock() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/seller_return_policy");
  }

  @Override
  public By returnPolicyTitle() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/return_policy_title");
  }

  @Override
  public By returnPolicyLineItem() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/tv_return");
  }

  @Override
  public By returnsTabInPurchaseHistory() {
    return AppiumBy.accessibilityId("RETURNS");
  }

  @Override
  public By returnOrderSearch() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/return_order_searchView");
  }

  @Override
  public By returnFilter() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/returnFilter");
  }

  @Override
  public By refundBuyerPackage() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/refund_buyer_package");
  }

  @Override
  public By purchaseHistoryOrdersList() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/vpgrPurchase");
  }
}