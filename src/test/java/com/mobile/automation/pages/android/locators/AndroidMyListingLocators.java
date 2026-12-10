package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.MyListingLocators;
import org.openqa.selenium.By;

public class AndroidMyListingLocators implements MyListingLocators {

  private static final String PKG = "com.bynfor.dev";

  @Override
  public By addListingFab() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/fab_add_review");
  }

  @Override
  public By listingTabs() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/tbltAuctions");
  }

  @Override
  public By emptyListMessage() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/tvMessage");
  }
}