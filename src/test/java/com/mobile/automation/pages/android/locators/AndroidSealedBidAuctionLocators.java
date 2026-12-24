package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.SealedBidAuctionLocators;
import org.openqa.selenium.By;

public class AndroidSealedBidAuctionLocators implements SealedBidAuctionLocators {

  private static final String PKG = "com.bynfor.dev";

  @Override
  public By sealedBidHomeEntry() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/tvSealedBid");
  }

  @Override
  public By auctionEventHomeEntry() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/tvAuctionEvent");
  }

  @Override
  public By firstSealedBidProductTile() {
    return AndroidLocatorSupport.uiAutomator(
        "new UiSelector().resourceId(\""
            + PKG
            + ":id/rvProduct\").childSelector(new UiSelector().className(\"android.widget.FrameLayout\").clickable(true).instance(0))");
  }

  @Override
  public By auctionDetailScroller() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/auctionDetail_nestedScrollViw");
  }

  @Override
  public By productDetailsScroller() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/ns_details_fragment");
  }

  @Override
  public By auctionEndLabel() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/auction_end_text");
  }

  @Override
  public By bidNowButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/btn_bid_now");
  }

  @Override
  public By placeBidAmountField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/etPlaceBidAmount");
  }

  @Override
  public By placeBidSubmitButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/btnPlace_bid");
  }

  @Override
  public By updateBidButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/btnUpdate_bid");
  }

  @Override
  public By bidInfoButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/imgBidInfo");
  }

  @Override
  public By biddingRulesCopy() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/tvBiddingRules");
  }

  @Override
  public By viewAllBidsButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/btnViewAllBid");
  }

  @Override
  public By auctionEventTitleField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/edt_auction_title");
  }

  @Override
  public By auctionEventCreatePreviewButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/btnAuctionCreatePreviewListings");
  }

  @Override
  public By sealedBidListingTypeCheckbox() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/checkbox_negotial_type_bid");
  }

  @Override
  public By bidAmountOnBidderScreen() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/etBidAmount");
  }
}