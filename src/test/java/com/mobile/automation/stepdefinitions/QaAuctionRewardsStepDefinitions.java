package com.mobile.automation.stepdefinitions;

import com.mobile.automation.pages.PageFactory;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class QaAuctionRewardsStepDefinitions {

  @When("I open wallet from the signed-in navigation drawer")
  public void openWallet() {
    PageFactory.homePage().openHamburgerMenu();
    PageFactory.drawerPage().waitForDrawer();
    PageFactory.drawerPage().openMyWalletFromDrawer();
    PageFactory.walletPage().assertWalletEntryVisible();
  }

  @Then("auction skill reward entry should be visible on auction details")
  public void assertSkillRewardEntry() {
    PageFactory.auctionRewardsPage().assertAuctionSkillRewardEntryVisible();
  }

  @Then("wallet ledger area should be reachable from the drawer")
  public void assertWalletLedger() {
    PageFactory.auctionRewardsPage().assertWalletLedgerAreaReachableFromDrawer();
  }

  @Then("reward fee or release rules should be documented")
  public void assertRewardFeeRules() {
    PageFactory.auctionRewardsPage().assertRewardFeeOrReleaseRulesCopy();
  }

  @Then("canceled or refunded reward handling copy should be shown")
  public void assertCanceledRewardCopy() {
    PageFactory.auctionRewardsPage().assertCanceledRefundRewardCopy();
  }

  @Then("sharing thresholds or Foundation deadline copy should be shown")
  public void assertSharingThresholds() {
    PageFactory.auctionRewardsPage().assertSharingOrFoundationThresholdCopy();
  }

  @Then("weekend party eligibility or join cutoff copy should be shown")
  public void assertWeekendParty() {
    PageFactory.auctionRewardsPage().assertWeekendPartyEligibilityCopy();
  }

  @When("I open the Moments tab for daily party rewards")
  public void openMomentsTab() {
    PageFactory.homePage().waitForHomeScreen();
    PageFactory.auctionRewardsPage().openMomentsTabForRewardSurfaces();
  }

  @Then("the daily party or Moments reward surface should be shown")
  public void assertMomentsRewardSurface() {
    PageFactory.auctionRewardsPage().assertDailyPartyOrMomentsRewardSurface();
  }
}