package com.mobile.automation.stepdefinitions;

import com.mobile.automation.pages.PageFactory;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class ForgotCredentialsStepDefinitions {

  @When("I open forgot username or password from login")
  public void iOpenForgotUsernameOrPasswordFromLogin() {
    PageFactory.loginPage().tapForgotCredentials();
  }

  @Then("the forgot credentials chooser should be displayed")
  public void theForgotCredentialsChooserShouldBeDisplayed() {
    PageFactory.forgotCredentialsPage().waitForForgotChooserDialog();
  }

  @When("I choose to recover my username")
  public void iChooseToRecoverMyUsername() {
    PageFactory.forgotCredentialsPage().selectForgotUsername();
  }

  @When("I choose to recover my password")
  public void iChooseToRecoverMyPassword() {
    PageFactory.forgotCredentialsPage().selectForgotPassword();
  }

  @And("I continue the forgot credentials flow")
  public void iContinueTheForgotCredentialsFlow() {
    PageFactory.forgotCredentialsPage().tapContinue();
  }

  @Then("the forgotten username reset screen should be displayed")
  public void theForgottenUsernameResetScreenShouldBeDisplayed() {
    PageFactory.forgotCredentialsPage().waitForResetUsernameScreen();
  }

  @Then("the forgotten password reset screen should be displayed")
  public void theForgottenPasswordResetScreenShouldBeDisplayed() {
    PageFactory.forgotCredentialsPage().waitForPasswordResetScreen();
  }

  @And("the password reset screen should offer phone delivery")
  public void thePasswordResetScreenShouldOfferPhoneDelivery() {
    PageFactory.forgotCredentialsPage().assertPhoneResetOptionVisible();
  }

  @And("I close the forgotten username reset screen")
  public void iCloseTheForgottenUsernameResetScreen() {
    PageFactory.forgotCredentialsPage().closeResetScreen();
  }
}