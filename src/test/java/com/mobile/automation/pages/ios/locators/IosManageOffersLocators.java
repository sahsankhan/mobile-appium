package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.ManageOffersLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosManageOffersLocators implements ManageOffersLocators {

  @Override
  public By manageOffersList() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Offers'");
  }

  @Override
  public By manageOffersTabLayout() {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeTabBar'");
  }

  @Override
  public By offerStatusLabel() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Reject'");
  }

  @Override
  public By payNowButton() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Pay'");
  }

  @Override
  public By offerCheckoutContainer() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Checkout'");
  }

  @Override
  public By historyTab(String label) {
    return AppiumBy.iOSNsPredicateString("label == '" + label.replace("'", "\\'") + "'");
  }
}