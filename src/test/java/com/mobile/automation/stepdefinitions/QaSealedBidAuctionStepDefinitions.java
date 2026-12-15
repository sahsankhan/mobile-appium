package com.mobile.automation.stepdefinitions;

import com.mobile.automation.pages.PageFactory;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class QaSealedBidAuctionStepDefinitions {

  @When("I open the sealed bid catalog from the home feed")
  public void openSealedBidCatalog() {
    PageFactory.sealedBidAuctionPage().openSealedBidCatalogFromHome();
  }

  @When("I open the first sealed bid listing from the catalog")
  public void openFirstSealedBidListing() {
    PageFactory.sealedBidAuctionPage().openFirstSealedBidListingFromCatalog();
  }

  @When("I open the auction event section from the home feed")
  public void openAuctionEventSection() {
    PageFactory.sealedBidAuctionPage().openAuctionEventSectionFromHome();
  }

  @When("I tap bid now on the auction details screen")
  public void tapBidNow() {
    PageFactory.sealedBidAuctionPage().tapBidNowOnAuctionDetail();
    PageFactory.ageVerificationPage().completeIfDisplayed();
    PageFactory.buyerShippingProfilePage().completeMinimalShippingProfileIfPrompted();
    PageFactory.identityVerificationPage().completeIfDisplayed();
  }

  @When("I submit a place bid amount on the bid form")
  public void submitPlaceBid() {
    PageFactory.sealedBidAuctionPage().submitPlaceBidAmountFromConfig();
  }

  @When("I open seller add listing for a sealed bid auction")
  public void openSellerSealedBidListing() {
    PageFactory.homePage().openHamburgerMenu();
    PageFactory.drawerPage().waitForDrawer();
    PageFactory.drawerPage().openMyListing();
    PageFactory.myListingPage().waitForMyListingScreen();
    PageFactory.myListingPage().tapAddListing();
    PageFactory.sealedBidAuctionPage().openSellerAddListingForSealedBid();
  }

  @Then("the sealed bid auction detail screen should be displayed")
  public void assertAuctionDetail() {
    PageFactory.sealedBidAuctionPage().assertSealedBidAuctionDetailVisible();
  }

  @Then("the placed bid should be locked after submit")
  public void assertBidImmutable() {
    PageFactory.sealedBidAuctionPage().assertBidPlacedWithoutImmediateEditOption();
  }

  @Then("confidential competitor bid amounts should not be visible")
  public void assertConfidentialBids() {
    PageFactory.sealedBidAuctionPage().assertCompetitorBidAmountsNotVisibleToBuyer();
  }

  @Then("bid tie-break rules should be documented in the UI")
  public void assertTieBreakRules() {
    PageFactory.sealedBidAuctionPage().assertBidTieBreakHelpVisible();
  }

  @Then("the auction event workspace should be displayed")
  public void assertAuctionEventWorkspace() {
    PageFactory.sealedBidAuctionPage().assertAuctionEventListingWorkspaceVisible();
  }

  @Then("auction event visibility or participant access should be shown")
  public void assertAuctionEventVisibility() {
    PageFactory.sealedBidAuctionPage().assertAuctionEventVisibilityControlsPresent();
  }

  @Then("sealed bid listing reserve and schedule fields should be reachable")
  public void assertSealedBidListingFields() {
    PageFactory.sealedBidAuctionPage().assertSealedBidListingReserveAndScheduleFieldsReachable();
  }
}