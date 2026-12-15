package com.mobile.automation.stepdefinitions;

import com.mobile.automation.pages.PageFactory;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/** Android Execution — Referrals & Distributor (MOB-RR-174–193). */
public class QaReferralsDistributorStepDefinitions {

  @When("I open partnership programs {string} from the signed-in drawer")
  public void iOpenPartnershipProgramsFromTheSignedInDrawer(String item) {
    PageFactory.homePage().waitForHomeScreen();
    PageFactory.homePage().dismissMomentRewardBannerIfPresent();
    PageFactory.homePage().openHamburgerMenu();
    PageFactory.drawerPage().waitForDrawer();
    PageFactory.drawerPage().openPartnershipProgramsItem(item);
    PageFactory.homePage().dismissMomentRewardBannerIfPresent();
  }

  @Then("the Bynfor become a partner hub should be displayed")
  public void theBynforBecomeAPartnerHubShouldBeDisplayed() {
    PageFactory.referralsPartnershipPage().assertBecomePartnerHubVisible();
  }

  @When("I select the partnership hub tab {string}")
  public void iSelectThePartnershipHubTab(String tabLabel) {
    PageFactory.referralsPartnershipPage().selectPartnershipHubTab(tabLabel);
  }

  @Then("the partnership reference record panel should be displayed")
  public void thePartnershipReferenceRecordPanelShouldBeDisplayed() {
    PageFactory.referralsPartnershipPage().assertReferenceRecordPanelVisible();
  }

  @Then("the partnership history tab should be available")
  public void thePartnershipHistoryTabShouldBeAvailable() {
    PageFactory.referralsPartnershipPage().assertPartnershipHistoryTabSelected();
  }

  @Then("the become a partner application tab should be available")
  public void theBecomeAPartnerApplicationTabShouldBeAvailable() {
    PageFactory.referralsPartnershipPage().assertBecomePartnerApplicationTabSelected();
  }

  @Then("the partnership screen title should include {string}")
  public void thePartnershipScreenTitleShouldInclude(String fragment) {
    PageFactory.referralsPartnershipPage().assertDrawerDestinationLoaded(fragment);
  }

  @And("partnership screen copy should mention {string}")
  public void partnershipScreenCopyShouldMention(String fragment) {
    PageFactory.referralsPartnershipPage().assertOnScreenCopy(fragment);
  }

  @When("I navigate back from the current partnership screen")
  public void iNavigateBackFromTheCurrentPartnershipScreen() {
    PageFactory.referralsPartnershipPage().navigateBack();
  }
}