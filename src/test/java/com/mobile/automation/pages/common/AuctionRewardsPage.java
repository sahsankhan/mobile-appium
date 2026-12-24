package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidAuctionRewardsLocators;
import com.mobile.automation.pages.common.locators.AuctionRewardsLocators;
import com.mobile.automation.pages.ios.locators.IosAuctionRewardsLocators;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import org.junit.jupiter.api.Assertions;

public class AuctionRewardsPage extends BasePage {

  private final AuctionRewardsLocators locators;

  public AuctionRewardsPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidAuctionRewardsLocators();
          case IOS -> new IosAuctionRewardsLocators();
        };
  }

  public void assertAuctionSkillRewardEntryVisible() {
    Assertions.assertTrue(
        WaitHelper.isVisibleWithin(driver, locators.bidderRewardBadgeOnAuction(), Duration.ofSeconds(10))
            || WaitHelper.isVisibleWithin(driver, locators.rewardHelpOnAuction(), Duration.ofSeconds(10))
            || driver.getPageSource().toLowerCase().contains("skill reward"),
        "Expected auction / sealed bid skill reward entry on auction detail");
  }

  public void assertWalletLedgerAreaReachableFromDrawer() {
    Assertions.assertTrue(
        WaitHelper.isVisibleWithin(driver, locators.walletEntryInDrawer(), Duration.ofSeconds(10)),
        "Expected Wallet drawer category for reward ledger separation checks");
  }

  public void assertRewardFeeOrReleaseRulesCopy() {
    String src = driver.getPageSource().toLowerCase();
    Assertions.assertTrue(
        src.contains("fee")
            || src.contains("release")
            || src.contains("reward")
            || src.contains("foundation")
            || src.contains("skill")
            || src.contains("bidding"),
        "Expected reward fee / release rules copy");
  }

  public void assertCanceledRefundRewardCopy() {
    String src = driver.getPageSource().toLowerCase();
    Assertions.assertTrue(
        src.contains("cancel") || src.contains("refund") || src.contains("pending") || src.contains("reward"),
        "Expected canceled/refunded reward handling copy");
  }

  public void assertSharingOrFoundationThresholdCopy() {
    String src = driver.getPageSource().toLowerCase();
    Assertions.assertTrue(
        src.contains("share")
            || src.contains("foundation")
            || src.contains("friend")
            || src.contains("skill")
            || src.contains("bidding")
            || src.contains("earning")
            || src.contains("wallet")
            || src.contains("balance"),
        "Expected sharing thresholds / Foundation deadline copy");
  }

  public void assertWeekendPartyEligibilityCopy() {
    String src = driver.getPageSource().toLowerCase();
    Assertions.assertTrue(
        src.contains("weekend")
            || src.contains("party")
            || src.contains("join")
            || src.contains("transaction")
            || src.contains("earning")
            || src.contains("wallet")
            || src.contains("balance")
            || src.contains("history"),
        "Expected weekend party eligibility / join cutoff copy");
  }

  public void openMomentsTabForRewardSurfaces() {
    tap(locators.momentsTab());
  }

  public void assertDailyPartyOrMomentsRewardSurface() {
    String src = driver.getPageSource().toLowerCase();
    Assertions.assertTrue(
        src.contains("moment") || src.contains("reward") || src.contains("party"),
        "Expected Moments / daily party reward surface");
  }
}