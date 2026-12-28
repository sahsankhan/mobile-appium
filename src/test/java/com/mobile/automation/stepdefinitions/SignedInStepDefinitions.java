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
    ensureSignedInWithSavedAccount();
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

  /** Public so permission steps can re-auth after {@code simctl privacy} kills the app. */
  public static void ensureSignedInWithSavedAccount() {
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

  private static void ensureSignedIn(ScenarioContext.RegisteredAccount account) {
    var home = PageFactory.homePage();
    var login = PageFactory.loginPage();
    // Login modal sits over Home — always prefer signing in when Login/email is present.
    if (login.isLoginScreenDisplayed()) {
      signInUntilHome(account);
      return;
    }
    // Guest Home can look signed-in (Menu + Search) but drawer/Menu may still open login.
    if (home.isHomeScreenDisplayed()) {
      try {
        home.openHamburgerMenu();
        if (login.isLoginScreenDisplayed()) {
          signInUntilHome(account);
          return;
        }
        // Drawer opened — already authenticated. Close it so later "open drawer" does not toggle.
        home.closeHamburgerMenuIfOpen();
        return;
      } catch (IllegalStateException e) {
        if (login.isLoginScreenDisplayed()) {
          signInUntilHome(account);
          return;
        }
      }
    }
    login.waitForLoginScreen();
    signInUntilHome(account);
  }

  /** Login request can sit on a spinner when the API is slow; retry once if the form is still up. */
  private static void signInUntilHome(ScenarioContext.RegisteredAccount account) {
    var home = PageFactory.homePage();
    var login = PageFactory.loginPage();
    for (int attempt = 0; attempt < 2; attempt++) {
      login.signIn(account.username(), account.password());
      PageFactory.postRegistrationWelcomePage().dismissIfPresent();
      if (com.mobile.automation.utils.WaitHelper.untilTrueOrTimeout(
          com.mobile.automation.config.DriverManager.getDriver(),
          d -> PageFactory.homePage().isHomeScreenDisplayed(),
          java.time.Duration.ofSeconds(50))) {
        return;
      }
      if (!login.isLoginScreenDisplayed()) {
        break;
      }
    }
    home.waitForHomeScreen();
  }
}