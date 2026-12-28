package com.mobile.automation.stepdefinitions;

import com.mobile.automation.config.TestConfig;
import com.mobile.automation.pages.PageFactory;
import com.mobile.automation.utils.ScenarioContext;
import io.cucumber.java.PendingException;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class LoginStepDefinitions {

  @Given("the Bynfor login screen is displayed")
  public void theBynforLoginScreenIsDisplayed() {
    PageFactory.loginPage().waitForLoginScreen();
  }

  @Then("the login screen should show email and password fields")
  public void theLoginScreenShouldShowEmailAndPasswordFields() {
    PageFactory.loginPage().assertLoginFormVisible();
  }

  @When("I enter username {string} and password {string}")
  public void iEnterUsernameAndPassword(String username, String password) {
    PageFactory.loginPage().enterCredentials(username, password);
  }

  @And("I tap sign in")
  public void iTapSignIn() {
    PageFactory.loginPage().tapSignIn();
  }

  @Given("I sign in as {string} with password {string}")
  public void iSignInAsWithPassword(String email, String password) {
    PageFactory.loginPage().signIn(email, password);
  }

  @When("I sign in with configured test credentials")
  public void iSignInWithConfiguredTestCredentials() {
    // Username works on login; email of the same account can return "bad credentials".
    String identity = TestConfig.get("test.user.username");
    if (identity.isBlank()) {
      identity = TestConfig.get("test.user.email");
    }
    String password = TestConfig.get("test.user.password");
    if (identity.isBlank() || password.isBlank()) {
      throw new PendingException(
          "Set test.user.username (or test.user.email) and test.user.password in config.properties or -D system properties");
    }
    PageFactory.loginPage().signIn(identity, password);
  }

  @Then("I should still be on the login screen")
  public void iShouldStillBeOnTheLoginScreen() {
    PageFactory.loginPage().assertStillOnLoginScreen();
  }

  @Then("I should be signed in past the login screen")
  public void iShouldBeSignedInPastTheLoginScreen() {
    PageFactory.loginPage().waitUntilLeftLoginScreen();
  }

  @When("I sign in with the registered account credentials")
  public void iSignInWithTheRegisteredAccountCredentials() {
    var account = ScenarioContext.getLastRegisteredAccount();
    var loginPage = PageFactory.loginPage();
    PageFactory.postRegistrationWelcomePage().dismissIfPresent();
    PageFactory.registerPage().closeIfOnRegisterScreen();
    if (loginPage.isPastLoginScreen()) {
      return;
    }
    if (!loginPage.isLoginScreenDisplayed()) {
      throw new IllegalStateException(
          "Neither login nor home after register — check target/screenshots/ for the current screen");
    }
    loginPage.signIn(account.loginIdentity(), account.password());
  }
}