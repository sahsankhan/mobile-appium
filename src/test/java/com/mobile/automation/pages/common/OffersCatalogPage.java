package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.config.TestConfig;
import com.mobile.automation.pages.PageFactory;
import io.appium.java_client.AppiumDriver;
import org.junit.jupiter.api.Assertions;

/** Home → Best Offer carousel discovery without cyclic imports in HomePage. */
public class OffersCatalogPage extends BasePage {

  public OffersCatalogPage(AppiumDriver driver, Platform platform) {
    super(driver);
  }

  public void openBestOfferListingAtConfiguredIndex() {
    int index = TestConfig.getInt("test.offer.best.listing.index", 0);
    PageFactory.homePage().openBestOfferListingAtIndex(index);
  }

  public void openBestOfferListingWithOfferTypeContaining(String keyword) {
    int max = TestConfig.getInt("test.offer.catalog.scan.max", 6);
    for (int i = 0; i < max; i++) {
      PageFactory.homePage().openBestOfferListingAtIndex(i);
      if (PageFactory.productDetailsPage().offerTypeTextContains(keyword)) {
        return;
      }
      PageFactory.productDetailsPage().navigateBackToHomeIfPossible();
      PageFactory.homePage().waitForHomeScreen();
    }
    Assertions.fail(
        "No Best Offer listing found with offer type containing: " + keyword + " (scanned " + max + ")");
  }
}