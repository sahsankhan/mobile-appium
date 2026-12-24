package com.mobile.automation.stepdefinitions;

import com.mobile.automation.pages.PageFactory;
import io.cucumber.java.PendingException;
import io.cucumber.java.en.Then;

/** Seller Lifecycle (MOB-RR-021–030) and seller offer decisions (032, 038). */
public class QaSellerLifecycleStepDefinitions {

  @Then("the simple listing composer should be displayed")
  public void theSimpleListingComposerShouldBeDisplayed() {
    PageFactory.myListingPage().assertSimpleListingComposer();
  }

  @Then("the detailed listing composer should show additional fields")
  public void theDetailedListingComposerShouldShowAdditionalFields() {
    PageFactory.myListingPage().assertDetailedListingFieldsPresent();
  }

  @Then("my listings should show the edit entry point")
  public void myListingsShouldShowTheEditEntryPoint() {
    PageFactory.myListingPage().assertListingEditEntry();
  }

  @Then("bulk listing import should stay off the mobile create path")
  public void bulkListingImportShouldStayOffTheMobileCreatePath() {
    PageFactory.myListingPage().assertBulkImportNotOnMobile();
  }

  @Then("my listings should not show stale buyer checkout")
  public void myListingsShouldNotShowStaleBuyerCheckout() {
    PageFactory.myListingPage().assertNoStaleBuyerOrderChrome();
  }

  @Then("the listing composer should not bypass admin approval")
  public void theListingComposerShouldNotBypassAdminApproval() {
    PageFactory.myListingPage().assertNoAdminApprovalBypass();
  }

  @Then("this seller lifecycle case is not yet automated")
  public void thisSellerLifecycleCaseIsNotYetAutomated() {
    throw new PendingException(
        "Needs a live seller order, invoice, payout, or a second buyer offer — not only the"
            + " listing shell");
  }
}
