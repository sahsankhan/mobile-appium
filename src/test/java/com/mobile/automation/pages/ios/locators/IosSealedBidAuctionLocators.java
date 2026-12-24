package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.SealedBidAuctionLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosSealedBidAuctionLocators implements SealedBidAuctionLocators {

  @Override
  public By sealedBidHomeEntry() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'SEALED BID'");
  }

  @Override
  public By auctionEventHomeEntry() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Auction Event'");
  }

  @Override
  public By firstSealedBidProductTile() {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeCell'");
  }

  @Override
  public By auctionDetailScroller() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Auction Details'");
  }

  @Override
  public By productDetailsScroller() {
    return AppiumBy.iOSNsPredicateString("label == 'Product Details'");
  }

  @Override
  public By auctionEndLabel() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'end'");
  }

  @Override
  public By bidNowButton() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Bid'");
  }

  @Override
  public By placeBidAmountField() {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeTextField'");
  }

  @Override
  public By placeBidSubmitButton() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Place'");
  }

  @Override
  public By updateBidButton() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Update'");
  }

  @Override
  public By bidInfoButton() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Info'");
  }

  @Override
  public By biddingRulesCopy() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Bidding Rules'");
  }

  @Override
  public By viewAllBidsButton() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'View All'");
  }

  @Override
  public By auctionEventTitleField() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'title'");
  }

  @Override
  public By auctionEventCreatePreviewButton() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Create'");
  }

  @Override
  public By sealedBidListingTypeCheckbox() {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeSwitch'");
  }

  @Override
  public By bidAmountOnBidderScreen() {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeTextField'");
  }
}