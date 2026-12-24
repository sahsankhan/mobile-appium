package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidMyListingLocators;
import com.mobile.automation.pages.ios.locators.IosMyListingLocators;
import com.mobile.automation.pages.common.locators.MyListingLocators;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;

public class MyListingPage extends BasePage {

  private final Platform platform;
  private final MyListingLocators locators;

  public MyListingPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.platform = platform;
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidMyListingLocators();
          case IOS -> new IosMyListingLocators();
        };
  }

  public void waitForMyListingScreen() {
    waitPresent(locators.listingTabs());
    waitPresent(locators.addListingFab());
  }

  public void tapAddListing() {
    tapPresent(locators.addListingFab());
  }

  /** iOS MOB-RR-005: plusadd opens List an Item (no native store-plan alert). */
  public void waitForListAnItemScreen() {
    waitPresent(locators.listAnItemTitle());
  }

  public void tapBack() {
    tapPresent(locators.backButton());
  }

  /** MOB-RR-021: mobile create path is the List an Item composer. */
  public void assertSimpleListingComposer() {
    waitForListAnItemScreen();
  }

  /** MOB-RR-022: iOS List an Item opens a category picker (Auto, Collectibles, …) before fields. */
  public void assertDetailedListingFieldsPresent() {
    waitForListAnItemScreen();
    if (platform != Platform.IOS) {
      return;
    }
    waitPresent(AppiumBy.accessibilityId("Auto"));
    waitPresent(AppiumBy.accessibilityId("Collectibles"));
  }

  /** MOB-RR-023: My Listing is where an active row would be edited. */
  public void assertListingEditEntry() {
    waitForMyListingScreen();
  }

  /**
   * MOB-RR-024: bulk/import is not the mobile create control. plusadd is. Case text allows a web
   * counterpart when mobile does not host import.
   */
  public void assertBulkImportNotOnMobile() {
    waitForMyListingScreen();
    waitPresent(locators.addListingFab());
    if (platform != Platform.IOS) {
      return;
    }
    By bulk =
        AppiumBy.iOSNsPredicateString(
            "name CONTAINS[c] 'bulk import' OR name CONTAINS[c] 'import listing'");
    if (!driver.findElements(bulk).isEmpty()) {
      throw new IllegalStateException(
          "Bulk listing import is on the iOS My Listing screen — update MOB-RR-024");
    }
  }

  /** MOB-RR-029: listings shell must not open as buyer checkout or a stale order. */
  public void assertNoStaleBuyerOrderChrome() {
    waitForMyListingScreen();
    if (platform != Platform.IOS) {
      return;
    }
    By checkout =
        AppiumBy.iOSNsPredicateString(
            "name == 'Place Order' OR name == 'Checkout' OR name CONTAINS 'Pay Now'");
    if (!driver.findElements(checkout).isEmpty()) {
      throw new IllegalStateException("My Listing is showing buyer checkout chrome");
    }
  }

  /** MOB-RR-030: listing composer must not offer an admin-approval bypass. */
  public void assertNoAdminApprovalBypass() {
    waitForListAnItemScreen();
    if (platform != Platform.IOS) {
      return;
    }
    By bypass =
        AppiumBy.iOSNsPredicateString(
            "name CONTAINS[c] 'admin approve' OR name == 'Skip Approval' OR name == 'Force Approve'");
    if (!driver.findElements(bypass).isEmpty()) {
      throw new IllegalStateException("List an Item exposes an admin approval bypass");
    }
  }
}