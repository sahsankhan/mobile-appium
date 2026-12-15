package com.mobile.automation.stepdefinitions;

import com.mobile.automation.pages.PageFactory;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/** Android Execution — Buyer Purchase (MOB-RR-009–020). */
public class QaBuyerPurchaseStepDefinitions {

  @When("I open instant buy listings from the home feed")
  public void iOpenInstantBuyListingsFromTheHomeFeed() {
    PageFactory.homePage().openInstantBuyListingsFromHome();
  }

  @When("I open the first instant buy product from the listings")
  public void iOpenTheFirstInstantBuyProductFromTheListings() {
    PageFactory.homePage().openFirstPricedInstantBuyProduct();
  }

  @When("I open a second priced instant buy product from the listings")
  public void iOpenASecondPricedInstantBuyProductFromTheListings() {
    PageFactory.homePage().openSecondPricedInstantBuyProductIfPresent();
  }

  @Then("the product details should offer buy now and add to cart")
  public void theProductDetailsShouldOfferBuyNowAndAddToCart() {
    PageFactory.productDetailsPage().assertBuyNowAndAddToCartVisible();
  }

  @When("I tap buy now on the product details screen")
  public void iTapBuyNowOnTheProductDetailsScreen() {
    PageFactory.productDetailsPage().tapBuyNow();
  }

  @When("I tap buy now twice in quick succession on the product details screen")
  public void iTapBuyNowTwiceInQuickSuccessionOnTheProductDetailsScreen() {
    PageFactory.productDetailsPage().tapBuyNowTwiceInQuickSuccession();
  }

  @When("I tap add to cart on the product details screen")
  public void iTapAddToCartOnTheProductDetailsScreen() {
    PageFactory.productDetailsPage().tapAddToCart();
  }

  @And("I complete age verification if prompted")
  public void iCompleteAgeVerificationIfPrompted() {
    PageFactory.ageVerificationPage().completeIfDisplayed();
  }

  @And("I complete buyer shipping profile if prompted")
  public void iCompleteBuyerShippingProfileIfPrompted() {
    PageFactory.buyerShippingProfilePage().completeMinimalShippingProfileIfPrompted();
  }

  @And("I complete identity verification if prompted")
  public void iCompleteIdentityVerificationIfPrompted() {
    PageFactory.identityVerificationPage().completeIfDisplayed();
  }

  @When("I open the toolbar shopping cart")
  public void iOpenTheToolbarShoppingCart() {
    PageFactory.homePage().openToolbarShoppingCart();
  }

  @Then("the shopping cart screen should be displayed")
  public void theShoppingCartScreenShouldBeDisplayed() {
    PageFactory.shoppingCartPage().assertShoppingCartScreenDisplayed();
  }

  @Then("the shopping cart should list at least one line item")
  public void theShoppingCartShouldListAtLeastOneLineItem() {
    PageFactory.shoppingCartPage().assertShoppingCartHasLineItems();
  }

  @When("I proceed toward checkout from the shopping cart")
  public void iProceedTowardCheckoutFromTheShoppingCart() {
    PageFactory.checkoutPage().proceedFromCartIfCheckoutButtonVisible();
  }

  @Then("a checkout summary or payment step should be shown")
  public void aCheckoutSummaryOrPaymentStepShouldBeShown() {
    PageFactory.checkoutPage().assertCheckoutSummaryOrPaymentStepVisible();
  }

  @Then("tax or order total should be visible on checkout")
  public void taxOrOrderTotalShouldBeVisibleOnCheckout() {
    PageFactory.checkoutPage().assertTaxOrTotalLineVisible();
  }

  @When("I change the shipping city on the buyer profile if prompted")
  public void iChangeTheShippingCityOnTheBuyerProfileIfPrompted() {
    PageFactory.buyerShippingProfilePage().updateShippingCityIfPrompted("Brooklyn");
  }

  @Then("promo coupon or gift card entry should be available")
  public void promoCouponOrGiftCardEntryShouldBeAvailable() {
    PageFactory.checkoutPage().assertPromoOrCouponEntryVisible();
  }

  @When("I review shipping and pickup options on checkout")
  public void iReviewShippingAndPickupOptionsOnCheckout() {
    PageFactory.checkoutPage().assertShippingOptionsVisible();
  }

  @When("I choose local pickup on checkout when offered")
  public void iChooseLocalPickupOnCheckoutWhenOffered() {
    PageFactory.checkoutPage().selectLocalPickupIfVisible();
  }

  @Then("local pickup or order summary should be shown")
  public void localPickupOrOrderSummaryShouldBeShown() {
    PageFactory.checkoutPage().assertLocalPickupOrOrderSummaryVisible();
  }

  @When("I open purchase history from the my shopping drawer")
  public void iOpenPurchaseHistoryFromTheMyShoppingDrawer() {
    PageFactory.homePage().openHamburgerMenu();
    PageFactory.drawerPage().waitForDrawer();
    PageFactory.drawerPage().openMyShoppingPurchaseHistory();
  }

  @When("I open the purchase history orders tab")
  public void iOpenThePurchaseHistoryOrdersTab() {
    PageFactory.purchaseHistoryPage().openStatusTab("ORDERS");
  }

  @Then("purchase history should show paid and canceled status tabs")
  public void purchaseHistoryShouldShowPaidAndCanceledStatusTabs() {
    PageFactory.purchaseHistoryPage().assertPurchaseHistoryStatusTabsVisible();
  }

  @When("I open the sealed bid section from home")
  public void iOpenTheSealedBidSectionFromHome() {
    PageFactory.homePage().openSealedBidSectionFromHome();
  }

  @And("I add a priced instant buy item to the cart from product details")
  public void iAddAPricedInstantBuyItemToTheCartFromProductDetails() {
    PageFactory.productDetailsPage().tapAddToCart();
    PageFactory.ageVerificationPage().completeIfDisplayed();
    PageFactory.buyerShippingProfilePage().completeMinimalShippingProfileIfPrompted();
  }

  @And("buyer checkout profile is complete for payment")
  public void buyerCheckoutProfileIsCompleteForPayment() {
    PageFactory.buyerShippingProfilePage().ensureCheckoutProfileComplete();
  }

  @And("I handle buyer gates and proceed from the shopping cart to payment")
  public void iHandleBuyerGatesAndProceedFromCartToPayment() {
    PageFactory.ageVerificationPage().completeIfDisplayed();
    PageFactory.buyerShippingProfilePage().completeMinimalShippingProfileIfPrompted();
    PageFactory.identityVerificationPage().completeIfDisplayed();
    PageFactory.shoppingCartPage()
        .ensureShoppingCartAfterBuyNowGates(
            PageFactory.productDetailsPage(), PageFactory.homePage());
    PageFactory.checkoutPage().proceedFromCartIfCheckoutButtonVisible();
  }

  @When("I complete payment with the Stripe test card")
  public void iCompletePaymentWithTheStripeTestCard() {
    PageFactory.stripePaymentPage().completePaymentWithStripeTestCard();
  }

  @Then("the order should show payment confirmation or receipt")
  public void theOrderShouldShowPaymentConfirmationOrReceipt() {
    PageFactory.orderConfirmationPage().assertPaymentConfirmationOrReceiptVisible();
  }

  @Then("a paid order should appear in purchase history orders")
  public void aPaidOrderShouldAppearInPurchaseHistoryOrders() {
    PageFactory.homePage().openHamburgerMenu();
    PageFactory.drawerPage().waitForDrawer();
    PageFactory.drawerPage().openMyShoppingPurchaseHistory();
    PageFactory.purchaseHistoryPage().assertOrdersTabShowsAtLeastOnePaidOrder();
  }

  @When("I submit payment again on the checkout screen")
  public void iSubmitPaymentAgainOnTheCheckoutScreen() {
    PageFactory.stripePaymentPage().attemptDuplicatePaymentSubmit();
  }
}