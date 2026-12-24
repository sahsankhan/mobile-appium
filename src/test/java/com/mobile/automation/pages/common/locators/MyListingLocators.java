package com.mobile.automation.pages.common.locators;

import org.openqa.selenium.By;

/** Seller → My Listing (MOB-RR-005). */
public interface MyListingLocators {

  By addListingFab();

  By listingTabs();

  By emptyListMessage();

  /** iOS add-listing category picker (MOB-RR-005). */
  By listAnItemTitle();

  By backButton();
}