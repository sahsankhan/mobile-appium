package com.mobile.automation.stepdefinitions;

import com.mobile.automation.pages.PageFactory;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class QaReturnsRefundsStepDefinitions {

  @When("I open the first featured product from the home feed for return policy")
  public void openFeaturedForReturnPolicy() {
    PageFactory.homePage().waitForHomeScreen();
    PageFactory.homePage().dismissMomentRewardBannerIfPresent();
    PageFactory.homePage().openFirstPricedInstantBuyProduct();
  }

  @When("I open returns from purchase history in the my shopping drawer")
  public void openReturnsFromPurchaseHistory() {
    PageFactory.homePage().openHamburgerMenu();
    PageFactory.drawerPage().waitForDrawer();
    PageFactory.drawerPage().openMyShoppingPurchaseHistory();
    PageFactory.returnsRefundsPage().openReturnsTabOnPurchaseHistory();
  }

  @Then("return policy should be visible on the product details screen")
  public void assertReturnPolicyOnPdp() {
    PageFactory.returnsRefundsPage().assertReturnPolicyVisibleOnProductDetails();
  }

  @Then("the returns workspace should be displayed")
  public void assertReturnsWorkspace() {
    PageFactory.returnsRefundsPage().assertReturnsWorkspaceVisible();
  }

  @Then("return eligibility or policy boundaries should be shown")
  public void assertReturnEligibility() {
    PageFactory.returnsRefundsPage().assertReturnEligibilityOrPolicyCopyPresent();
  }

  @Then("refund routing or tender options should be documented")
  public void assertRefundRouting() {
    PageFactory.returnsRefundsPage().assertRefundRoutingOrTenderCopyPresent();
  }

  @Then("return shipment or receipt workflow copy should be shown")
  public void assertReturnShipment() {
    PageFactory.returnsRefundsPage().assertReturnShipmentOrReceiptCopyPresent();
  }

  @Then("seller rejection or evidence escalation copy should be available")
  public void assertReturnEscalation() {
    PageFactory.returnsRefundsPage().assertReturnEscalationOrEvidenceCopyPresent();
  }

  @Then("cross-platform return continuation copy should be available")
  public void assertCrossPlatformReturn() {
    PageFactory.returnsRefundsPage().assertCrossPlatformReturnCopyPresent();
  }

  @When("I open refund package details on returns if available")
  public void openRefundPackage() {
    PageFactory.returnsRefundsPage().openRefundPackageIfPresentOnReturns();
  }
}