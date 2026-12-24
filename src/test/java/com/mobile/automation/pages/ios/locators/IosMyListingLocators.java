package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.MyListingLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

/** Seller → Listings — appium-mcp Dec 2026, iPhone 17 Simulator. */
public class IosMyListingLocators implements MyListingLocators {

  @Override
  public By addListingFab() {
    return AppiumBy.accessibilityId("plusadd");
  }

  @Override
  public By listingTabs() {
    return AppiumBy.iOSNsPredicateString(
        "type == 'XCUIElementTypeNavigationBar' AND name == 'Listings'");
  }

  @Override
  public By emptyListMessage() {
    // FLAKY: visible copy until iOS ids exist
    return AppiumBy.iOSNsPredicateString("label CONTAINS 'You have no listing'");
  }

  @Override
  public By listAnItemTitle() {
    return AppiumBy.iOSNsPredicateString(
        "type == 'XCUIElementTypeNavigationBar' AND name == 'List an Item'");
  }

  @Override
  public By backButton() {
    return AppiumBy.accessibilityId("Back");
  }
}
