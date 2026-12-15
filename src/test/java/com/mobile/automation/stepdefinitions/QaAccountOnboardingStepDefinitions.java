package com.mobile.automation.stepdefinitions;

import com.mobile.automation.pages.PageFactory;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/** Android Execution — Account & Onboarding (MOB-RR-00x). */
public class QaAccountOnboardingStepDefinitions {

  @And("the account profile should offer phone identity verification")
  public void theAccountProfileShouldOfferPhoneIdentityVerification() {
    PageFactory.accountProfilePage().assertIdentityVerificationFieldsVisible();
  }

  @When("I open seller store information from the drawer")
  public void iOpenSellerStoreInformationFromTheDrawer() {
    PageFactory.drawerPage().openSellerStoreInformation();
  }

  @Then("the seller store information form should be displayed")
  public void theSellerStoreInformationFormShouldBeDisplayed() {
    PageFactory.storeInformationPage().waitForStoreInformationForm();
  }

  @When("I open my listing from the seller drawer")
  public void iOpenMyListingFromTheSellerDrawer() {
    PageFactory.homePage().openHamburgerMenu();
    PageFactory.drawerPage().waitForDrawer();
    PageFactory.drawerPage().openMyListing();
  }

  @When("I start adding a listing from my listing")
  public void iStartAddingAListingFromMyListing() {
    PageFactory.myListingPage().waitForMyListingScreen();
    PageFactory.myListingPage().tapAddListing();
  }

  @Then("a store plan confirmation should be offered for new listings")
  public void aStorePlanConfirmationShouldBeOfferedForNewListings() {
    PageFactory.systemAlertPage().waitForAlertMessageContaining("store plan");
  }

  @And("I dismiss the store plan confirmation with cancel")
  public void iDismissTheStorePlanConfirmationWithCancel() {
    PageFactory.systemAlertPage().dismissAlertWithCancel();
  }

  @When("I choose phone delivery on the password reset screen")
  public void iChoosePhoneDeliveryOnThePasswordResetScreen() {
    PageFactory.forgotCredentialsPage().selectResetDeliveryByPhone();
  }

  @When("I open partnership programs {string} from the drawer")
  public void iOpenPartnershipProgramsFromTheDrawer(String item) {
    PageFactory.homePage().openHamburgerMenu();
    PageFactory.drawerPage().waitForDrawer();
    PageFactory.drawerPage().openPartnershipProgramsItem(item);
  }

  @When("I open the Partner Center site tab from home")
  public void iOpenThePartnerCenterSiteTabFromHome() {
    PageFactory.homePage().waitForHomeScreen();
    PageFactory.homePage().dismissMomentRewardBannerIfPresent();
    PageFactory.homePage().openPartnerCenterSiteTab();
  }

  @Then("the account membership profile label should be visible")
  public void theAccountMembershipProfileLabelShouldBeVisible() {
    PageFactory.accountProfilePage().assertMemberProfileLabelVisible();
  }

  @When("I open a featured product from the home feed")
  public void iOpenAFeaturedProductFromTheHomeFeed() {
    PageFactory.homePage().openFirstFeaturedProductFromHome();
  }

  @When("I open wallet from the drawer")
  public void iOpenWalletFromTheDrawer() {
    PageFactory.drawerPage().openWalletFromDrawer();
  }

  @Then("wallet or payment methods should be visible")
  public void walletOrPaymentMethodsShouldBeVisible() {
    PageFactory.walletPage().assertWalletEntryVisible();
  }
}