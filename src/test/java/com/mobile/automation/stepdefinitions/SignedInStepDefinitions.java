package com.mobile.automation.stepdefinitions;

import com.mobile.automation.pages.PageFactory;
import com.mobile.automation.utils.RegisteredAccountStore;
import com.mobile.automation.utils.ScenarioContext;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;

public class SignedInStepDefinitions {

  @Given("I am signed in with the last registered test account")
  public void iAmSignedInWithTheLastRegisteredTestAccount() {
    var account =
        RegisteredAccountStore.load()
            .orElseThrow(
                () ->
                    new IllegalStateException(
                        "No saved account — run @register-login or set test.user.username /"
                            + " test.user.password or config/last-registered-account.properties"));
    ScenarioContext.setLastRegisteredAccount(account);
    ensureSignedIn(account);
  }

  @When("I sign in with the last registered test account on the login screen")
  public void iSignInWithTheLastRegisteredTestAccountOnTheLoginScreen() {
    var account = ScenarioContext.getLastRegisteredAccount();
    PageFactory.loginPage().signIn(account.username(), account.password());
    PageFactory.postRegistrationWelcomePage().dismissIfPresent();
  }

  @And("I log out from the Bynfor app")
  public void iLogOutFromTheBynforApp() {
    PageFactory.homePage().waitForHomeScreen();
    PageFactory.homePage().openHamburgerMenu();
    PageFactory.drawerPage().tapLogOut();
    PageFactory.logoutDialogPage().confirmLogOut();
    PageFactory.loginPage().waitForLoginScreen();
  }

  private static void ensureSignedIn(ScenarioContext.RegisteredAccount account) {
    var home = PageFactory.homePage();
    var login = PageFactory.loginPage();
    if (home.isHomeScreenDisplayed()) {
      return;
    }
    if (login.isLoginScreenDisplayed()) {
      login.signIn(account.username(), account.password());
      PageFactory.postRegistrationWelcomePage().dismissIfPresent();
      home.waitForHomeScreen();
      return;
    }
    if (login.isPastLoginScreen()) {
      PageFactory.postRegistrationWelcomePage().dismissIfPresent();
      home.waitForHomeScreen();
      return;
    }
    throw new IllegalStateException(
        "Could not reach home or login — check target/screenshots for current screen");
  }
}