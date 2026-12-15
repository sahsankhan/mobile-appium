package com.mobile.automation.stepdefinitions;

import com.mobile.automation.pages.PageFactory;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class QaOffersStepDefinitions {

  @When("I open a best offer listing from the home feed")
  public void openBestOfferListingFromHome() {
    PageFactory.offersCatalogPage().openBestOfferListingAtConfiguredIndex();
  }

  @When("I open a best offer listing with {string} offer type from the home feed")
  public void openBestOfferListingByOfferType(String offerTypeKeyword) {
    PageFactory.offersCatalogPage().openBestOfferListingWithOfferTypeContaining(offerTypeKeyword);
  }

  @When("I tap make offer on the product details screen")
  public void tapMakeOfferOnPdp() {
    PageFactory.productDetailsPage().scrollToMakeOfferAndTap();
  }

  @When("I submit a below-threshold offer amount on the make offer form")
  public void submitBelowThresholdOffer() {
    PageFactory.makeOfferPage().submitBelowThresholdOfferFromConfig();
  }

  @Then("the offer should be rejected without creating a payable checkout")
  public void assertOfferRejectedWithoutCheckout() {
    PageFactory.makeOfferPage().assertOfferRejectedWithoutPayableCheckout();
    PageFactory.makeOfferPage().assertStripePaymentSheetNotShown();
  }

  @When("I open bids and offers from the my shopping drawer")
  public void openBidsOffersFromDrawer() {
    PageFactory.homePage().openHamburgerMenu();
    PageFactory.drawerPage().waitForDrawer();
    PageFactory.drawerPage().openMyShoppingBidsOffers();
  }

  @Then("manage offers should show the offer as rejected")
  public void assertManageOffersRejected() {
    PageFactory.manageOffersPage().assertBuyerOfferShowsRejectedStatus();
  }

  @Then("the rejected offer should not be payable from manage offers")
  public void assertRejectedOfferNotPayable() {
    PageFactory.manageOffersPage().assertRejectedOfferCannotBePaid();
  }

  @Then("buyer offer history should reflect the recent offer submission")
  public void assertBuyerOfferHistory() {
    PageFactory.manageOffersPage().assertBuyerOfferHistoryReflectsRecentSubmission();
  }
}