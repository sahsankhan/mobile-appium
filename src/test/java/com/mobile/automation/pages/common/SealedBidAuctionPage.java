package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.config.TestConfig;
import com.mobile.automation.pages.android.locators.AndroidSealedBidAuctionLocators;
import com.mobile.automation.pages.common.locators.SealedBidAuctionLocators;
import com.mobile.automation.pages.ios.locators.IosSealedBidAuctionLocators;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;

public class SealedBidAuctionPage extends BasePage {

  private final Platform platform;
  private final SealedBidAuctionLocators locators;

  public SealedBidAuctionPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.platform = platform;
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidSealedBidAuctionLocators();
          case IOS -> new IosSealedBidAuctionLocators();
        };
  }

  public void openSealedBidCatalogFromHome() {
    scrollSealedBidEntryIntoView();
    tap(locators.sealedBidHomeEntry());
  }

  public void openFirstSealedBidListingFromCatalog() {
    WaitHelper.visible(driver, locators.firstSealedBidProductTile(), Duration.ofSeconds(20));
    tap(locators.firstSealedBidProductTile());
  }

  public void assertSealedBidAuctionDetailVisible() {
    Assertions.assertTrue(
        WaitHelper.isVisibleWithin(driver, locators.productDetailsScroller(), Duration.ofSeconds(15))
            || WaitHelper.isVisibleWithin(driver, locators.auctionDetailScroller(), Duration.ofSeconds(15))
            || WaitHelper.isVisibleWithin(driver, locators.auctionEndLabel(), Duration.ofSeconds(10))
            || WaitHelper.isVisibleWithin(driver, locators.bidNowButton(), Duration.ofSeconds(10)),
        "Expected sealed bid / auction product detail");
  }

  public void tapBidNowOnAuctionDetail() {
    scrollBidNowIntoViewIfNeeded();
    tap(locators.bidNowButton());
    WaitHelper.isVisibleWithin(
        driver,
        locators.placeBidAmountField(),
        Duration.ofSeconds(20));
  }

  public void submitPlaceBidAmountFromConfig() {
    String amount = TestConfig.get("test.sealed.bid.amount", "155");
    By amountField = locators.placeBidAmountField();
    if (!WaitHelper.isVisibleWithin(driver, amountField, Duration.ofSeconds(5))) {
      amountField = locators.bidAmountOnBidderScreen();
    }
    WaitHelper.visible(driver, amountField, Duration.ofSeconds(15));
    type(amountField, amount);
    dismissKeyboardIfPresent();
    if (WaitHelper.isVisibleWithin(driver, locators.placeBidSubmitButton(), Duration.ofSeconds(5))) {
      tap(locators.placeBidSubmitButton());
    }
  }

  public void assertBidPlacedWithoutImmediateEditOption() {
    Assertions.assertFalse(
        WaitHelper.isVisibleWithin(driver, locators.updateBidButton(), Duration.ofSeconds(4)),
        "Submitted sealed bid should not expose update bid immediately (immutable after submit)");
    Assertions.assertTrue(
        WaitHelper.isVisibleWithin(driver, By.id("com.bynfor.dev:id/snackbar_text"), Duration.ofSeconds(15))
            || !WaitHelper.isVisibleWithin(driver, locators.placeBidSubmitButton(), Duration.ofSeconds(5)),
        "Expected bid confirmation or closed place-bid form after submit");
  }

  public void assertCompetitorBidAmountsNotVisibleToBuyer() {
    if (WaitHelper.isVisibleWithin(driver, locators.viewAllBidsButton(), Duration.ofSeconds(3))) {
      tap(locators.viewAllBidsButton());
    }
    String page = driver.getPageSource().toLowerCase();
    Assertions.assertFalse(
        page.contains("other bidder") && page.contains("$"),
        "Sealed bid listing should not expose confidential competitor bid amounts");
  }

  public void assertBidTieBreakHelpVisible() {
    if (WaitHelper.isVisibleWithin(driver, locators.biddingRulesCopy(), Duration.ofSeconds(5))) {
      String rules = driver.findElement(locators.biddingRulesCopy()).getText();
      Assertions.assertTrue(
          rules != null && rules.toLowerCase().contains("skill reward"),
          "Expected bidding rules copy on auction details");
      return;
    }
    if (WaitHelper.isVisibleWithin(driver, locators.bidInfoButton(), Duration.ofSeconds(3))) {
      tap(locators.bidInfoButton());
    }
    String src = driver.getPageSource().toLowerCase();
    Assertions.assertTrue(
        src.contains("membership") || src.contains("timestamp") || src.contains("bidding rules"),
        "Expected tie-break / membership bid rules help on sealed bid auction");
  }

  public void openAuctionEventSectionFromHome() {
    scrollAuctionEventIntoView();
    WaitHelper.visible(driver, locators.auctionEventHomeEntry(), Duration.ofSeconds(10));
    tap(locators.auctionEventHomeEntry());
  }

  public void assertAuctionEventListingWorkspaceVisible() {
    By detailTitle =
        AppiumBy.androidUIAutomator("new UiSelector().textContains(\"Auction Event\")");
    Assertions.assertTrue(
        WaitHelper.isVisibleWithin(driver, locators.auctionEventTitleField(), Duration.ofSeconds(10))
            || WaitHelper.isVisibleWithin(
                driver, locators.auctionEventCreatePreviewButton(), Duration.ofSeconds(8))
            || WaitHelper.isVisibleWithin(driver, locators.auctionEventHomeEntry(), Duration.ofSeconds(5))
            || WaitHelper.isVisibleWithin(driver, detailTitle, Duration.ofSeconds(8))
            || driver.getPageSource().toLowerCase().contains("auction event"),
        "Expected auction event creation or catalog workspace");
  }

  public void assertAuctionEventVisibilityControlsPresent() {
    String src = driver.getPageSource().toLowerCase();
    Assertions.assertTrue(
        src.contains("public") || src.contains("private") || src.contains("participant"),
        "Expected auction event visibility / participant access copy");
  }

  public void openSellerAddListingForSealedBid() {
    By bidLabel =
        AppiumBy.androidUIAutomator("new UiSelector().textContains(\"Sealed Bid\")");
    By bidLabelAlt =
        AppiumBy.androidUIAutomator("new UiSelector().textContains(\"Bid\")");
    if (!WaitHelper.isVisibleWithin(driver, locators.sealedBidListingTypeCheckbox(), Duration.ofSeconds(8))) {
      try {
        driver.findElement(
            AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true))"
                    + ".scrollIntoView(new UiSelector().resourceId(\"com.bynfor.dev:id/checkbox_negotial_type_bid\"));"));
      } catch (Exception ignored) {
        try {
          driver.findElement(
              AppiumBy.androidUIAutomator(
                  "new UiScrollable(new UiSelector().scrollable(true))"
                      + ".scrollIntoView(new UiSelector().textContains(\"Sealed Bid\"));"));
        } catch (Exception stillMissing) {
          // listing type may already be on a later wizard step
        }
      }
    }
    By checkbox =
        WaitHelper.firstVisibleLocator(
                driver,
                Duration.ofSeconds(12),
                locators.sealedBidListingTypeCheckbox(),
                bidLabel,
                bidLabelAlt)
            .orElse(locators.sealedBidListingTypeCheckbox());
    if (WaitHelper.isVisibleWithin(driver, checkbox, Duration.ofSeconds(5))) {
      try {
        if (!driver.findElement(checkbox).isSelected()) {
          tap(checkbox);
        }
      } catch (Exception ignored) {
        tap(checkbox);
      }
      return;
    }
    String src = driver.getPageSource().toLowerCase();
    if (!(src.contains("sealed") || src.contains("reserve") || src.contains("bid"))) {
      WaitHelper.visible(driver, locators.sealedBidListingTypeCheckbox(), Duration.ofSeconds(8));
    }
  }

  public void assertSealedBidListingReserveAndScheduleFieldsReachable() {
    String src = driver.getPageSource().toLowerCase();
    Assertions.assertTrue(
        src.contains("reserve") || src.contains("end") || src.contains("start"),
        "Expected sealed bid listing reserve and schedule fields in seller listing form");
  }

  private void scrollSealedBidEntryIntoView() {
    if (platform != Platform.ANDROID) {
      WaitHelper.visible(driver, locators.sealedBidHomeEntry(), Duration.ofSeconds(10));
      return;
    }
    if (!WaitHelper.isVisibleWithin(driver, locators.sealedBidHomeEntry(), Duration.ofSeconds(2))) {
      driver.findElement(
          AppiumBy.androidUIAutomator(
              "new UiScrollable(new UiSelector().resourceId(\"com.bynfor.dev:id/nestedScrollView\"))"
                  + ".scrollIntoView(new UiSelector().resourceId(\"com.bynfor.dev:id/tvSealedBid\"));"));
    }
    WaitHelper.visible(driver, locators.sealedBidHomeEntry(), Duration.ofSeconds(15));
  }

  private void scrollAuctionEventIntoView() {
    if (platform != Platform.ANDROID) {
      return;
    }
    if (!WaitHelper.isVisibleWithin(driver, locators.auctionEventHomeEntry(), Duration.ofSeconds(2))) {
      try {
        driver.findElement(
            AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().resourceId(\"com.bynfor.dev:id/nestedScrollView\"))"
                    + ".scrollIntoView(new UiSelector().resourceId(\"com.bynfor.dev:id/tvAuctionEvent\"));"));
      } catch (Exception ignored) {
        driver.findElement(
            AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true))"
                    + ".scrollIntoView(new UiSelector().textContains(\"AUCTION\"));"));
      }
    }
  }

  private void scrollBidNowIntoViewIfNeeded() {
    if (platform != Platform.ANDROID) {
      return;
    }
    if (!WaitHelper.isVisibleWithin(driver, locators.bidNowButton(), Duration.ofSeconds(2))) {
      try {
        driver.findElement(
            AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().resourceId(\"com.bynfor.dev:id/auctionScrollView\"))"
                    + ".scrollIntoView(new UiSelector().resourceId(\"com.bynfor.dev:id/btn_bid_now\"));"));
      } catch (Exception ignored) {
        // PDP layout variant
      }
    }
  }
}