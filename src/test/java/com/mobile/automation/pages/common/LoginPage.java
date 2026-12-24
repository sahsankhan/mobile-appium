package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.config.TestConfig;
import com.mobile.automation.pages.PageFactory;
import io.appium.java_client.AppiumBy;
import com.mobile.automation.pages.android.locators.AndroidLoginLocators;
import com.mobile.automation.pages.common.locators.LoginLocators;
import com.mobile.automation.pages.ios.locators.IosLoginLocators;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumDriver;

public class LoginPage extends BasePage {

  private final LoginLocators locators;

  public LoginPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidLoginLocators();
          case IOS -> new IosLoginLocators();
        };
  }

  public void waitForLoginScreen() {
    for (int i = 0; i < 6; i++) {
      dismissIosBlockingAlerts();
      if (WaitHelper.isPresentWithin(
              driver, locators.emailField(), java.time.Duration.ofSeconds(3))
          || WaitHelper.isPresentWithin(
              driver, locators.signInButton(), java.time.Duration.ofSeconds(2))) {
        WaitHelper.present(driver, locators.emailField(), java.time.Duration.ofSeconds(10));
        waitPresent(locators.passwordField());
        return;
      }
    }
    // Session may restore onto Home. Guest Menu often opens the login modal; signed-in Menu
    // opens the drawer (logout). Either path must end on the login form.
    if (PageFactory.homePage().isHomeScreenDisplayed()) {
      try {
        PageFactory.homePage().openHamburgerMenu();
      } catch (IllegalStateException e) {
        // Login/terms appeared while tapping Menu — that is the screen we want.
      }
      dismissIosBlockingAlerts();
      if (WaitHelper.isPresentWithin(
          driver, locators.emailField(), java.time.Duration.ofSeconds(5))) {
        waitPresent(locators.passwordField());
        return;
      }
      if (WaitHelper.isPresentWithin(
          driver, AppiumBy.accessibilityId("Setting"), java.time.Duration.ofSeconds(3))) {
        PageFactory.drawerPage().tapLogOut();
        PageFactory.logoutDialogPage().confirmLogOut();
        dismissIosBlockingAlerts();
      }
    }
    dismissIosBlockingAlerts();
    WaitHelper.present(driver, locators.emailField(), java.time.Duration.ofSeconds(30));
    waitPresent(locators.passwordField());
  }

  public boolean isLoginScreenDisplayed() {
    dismissIosBlockingAlerts();
    if (WaitHelper.isPresentWithin(
        driver, locators.signInButton(), java.time.Duration.ofSeconds(2))) {
      return true;
    }
    return WaitHelper.isPresentWithin(driver, locators.emailField(), java.time.Duration.ofSeconds(2))
        && WaitHelper.isPresentWithin(
            driver, locators.passwordField(), java.time.Duration.ofSeconds(1));
  }

  public void assertLoginFormVisible() {
    waitForLoginScreen();
    waitPresent(locators.signInButton());
  }

  /** MOB-RR-139: critical auth controls reachable on login (not a full a11y audit). */
  public void assertCriticalAuthControlsVisible() {
    assertLoginFormVisible();
    waitPresent(locators.forgotCredentialsLink());
    waitPresent(locators.registerLink());
  }

  public void enterCredentials(String email, String password) {
    dismissIosBlockingAlerts();
    type(locators.emailField(), email);
    type(locators.passwordField(), password);
    dismissKeyboardIfPresent();
  }

  public void tapSignIn() {
    dismissKeyboardIfPresent();
    dismissIosBlockingAlerts();
    tapPresent(locators.signInButton(), java.time.Duration.ofSeconds(15));
    acceptSystemDialogsIfShown();
  }

  public void signIn(String email, String password) {
    enterCredentials(email, password);
    tapSignIn();
  }

  public void tapForgotCredentials() {
    dismissIosBlockingAlerts();
    dismissKeyboardIfPresent();
    scrollForgotLinkIntoView();
    var link = WaitHelper.present(driver, locators.forgotCredentialsLink());
    try {
      link.click();
    } catch (Exception e) {
      driver.executeScript(
          "mobile: tap",
          java.util.Map.of("elementId", ((org.openqa.selenium.remote.RemoteWebElement) link).getId()));
    }
  }

  private void scrollForgotLinkIntoView() {
    try {
      driver.executeScript(
          "mobile: scroll",
          java.util.Map.of(
              "direction", "down",
              "predicateString", "name == 'Forgot Username or Password?'"));
    } catch (Exception ignored) {
      // Already on screen, or gesture not needed
    }
  }

  public void tapRegister() {
    tap(locators.registerLink());
  }

  public void assertStillOnLoginScreen() {
    dismissIosInvalidCredentialsAlert();
    waitPresent(locators.emailField());
    waitPresent(locators.signInButton());
  }

  /** Failed login covers the form; MCP showed email/Login {@code visible=false} until Okay. */
  private void dismissIosInvalidCredentialsAlert() {
    try {
      var okay = driver.findElements(AppiumBy.accessibilityId("Okay"));
      if (!okay.isEmpty()) {
        tapIosOrClick(okay.get(0));
      }
    } catch (Exception ignored) {
      // Alert not shown
    }
  }

  /** Waits until login email field disappears (signed in or navigated away from login). */
  public void waitUntilLeftLoginScreen() {
    WaitHelper.gone(driver, locators.emailField(), java.time.Duration.ofSeconds(90));
  }

  /** True when home (or post-register welcome) is shown and login fields are not. */
  public boolean isPastLoginScreen() {
    if (isLoginScreenDisplayed()) {
      return false;
    }
    String homeId =
        TestConfig.get("post.login.anchor.resource.id", "com.bynfor.dev:id/edt_product_search");
    if (!homeId.isBlank()
        && WaitHelper.isPresentWithin(
            driver, AppiumBy.id(homeId), java.time.Duration.ofSeconds(3))) {
      return true;
    }
    if (PageFactory.postRegistrationWelcomePage().isWelcomeVisible()) {
      return true;
    }
    if (WaitHelper.isPresentWithin(
        driver,
        AppiumBy.iOSNsPredicateString("name == 'Home' AND type == 'XCUIElementTypeButton'"),
        java.time.Duration.ofSeconds(3))) {
      return true;
    }
    return PageFactory.homePage().isHomeScreenDisplayed();
  }

  /** FLAKY (tier 5): XPath on system dialog text — acceptable only for OS prompts, not app UI. */
  private void acceptSystemDialogsIfShown() {
    for (String label : new String[] {"Allow", "While using the app", "Only this time", "OK"}) {
      try {
        var xpath =
            org.openqa.selenium.By.xpath(
                "//*[contains(@text,'" + label + "') or contains(@label,'" + label + "')]");
        if (driver.findElement(xpath).isDisplayed()) {
          driver.findElement(xpath).click();
        }
      } catch (Exception ignored) {
        // Not shown
      }
    }
  }
}