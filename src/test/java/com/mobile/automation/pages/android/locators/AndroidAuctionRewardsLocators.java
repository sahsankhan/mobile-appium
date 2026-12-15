package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.AuctionRewardsLocators;
import org.openqa.selenium.By;

public class AndroidAuctionRewardsLocators implements AuctionRewardsLocators {

  private static final String PKG = "com.bynfor.dev";

  @Override
  public By bidderRewardBadgeOnAuction() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/ivBidderReward");
  }

  @Override
  public By walletEntryInDrawer() {
    return AndroidLocatorSupport.uiAutomator(
        "new UiSelector().resourceId(\"com.bynfor.dev:id/listTitle\").text(\"Wallet\")");
  }

  @Override
  public By momentsTab() {
    return AndroidLocatorSupport.accessibilityOrResourceId("Moments", PKG + ":id/dashboard_Moments");
  }

  @Override
  public By rewardHelpOnAuction() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/tvBiddingRules");
  }
}