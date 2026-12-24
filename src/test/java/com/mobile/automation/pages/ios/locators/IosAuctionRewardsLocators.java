package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.AuctionRewardsLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosAuctionRewardsLocators implements AuctionRewardsLocators {

  @Override
  public By bidderRewardBadgeOnAuction() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Reward'");
  }

  @Override
  public By walletEntryInDrawer() {
    return AppiumBy.iOSNsPredicateString("label == 'Wallet'");
  }

  @Override
  public By momentsTab() {
    return AppiumBy.iOSNsPredicateString("label == 'Moments'");
  }

  @Override
  public By rewardHelpOnAuction() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Skill Reward'");
  }
}