package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.MyListingLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosMyListingLocators implements MyListingLocators {

  @Override
  public By addListingFab() {
    return AppiumBy.iOSNsPredicateString("name CONTAINS 'fab_add_review'");
  }

  @Override
  public By listingTabs() {
    return AppiumBy.iOSNsPredicateString("name CONTAINS 'tbltAuctions'");
  }

  @Override
  public By emptyListMessage() {
    return AppiumBy.iOSNsPredicateString("name CONTAINS 'tvMessage'");
  }
}