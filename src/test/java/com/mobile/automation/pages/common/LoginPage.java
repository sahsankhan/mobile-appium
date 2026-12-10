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
    waitVisible(locators.emailField());
    waitVisible(locators.passwordField());
  }

  public boolean isLoginScreenDisplayed() {
    return isVisible(locators.emailField()) && isVisible(locators.passwordField());
  }

  public void assertLoginFormVisible() {
    waitForLoginScreen();
    waitVisible(locators.signInButton());
  }

  /** MOB-RR-139: critical auth controls reachable on login (not a full a11y audit). */
  public void assertCriticalAuthControlsVisible() {
    assertLoginFormVisible();
    waitVisible(locators.forgotCredentialsLink());
    waitVisible(locators.registerLink());
  }

  public void enterCredentials(String email, String password) {
    type(locators.emailField(), email);
    type(locators.passwordField(), password);
    dismissKeyboardIfPresent();
  }

  public void tapSignIn() {
    WaitHelper.clickable(driver, locators.signInButton()).click();
    acceptSystemDialogsIfShown();
  }

  public void signIn(String email, String password) {
    enterCredentials(email, password);
    tapSignIn();
  }

  public void tapForgotCredentials() {
    tap(locators.forgotCredentialsLink());
  }

  public void tapRegister() {
    tap(locators.registerLink());
  }

  public void assertStillOnLoginScreen() {
    waitVisible(locators.emailField());
    waitVisible(locators.signInButton());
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
        && WaitHelper.isVisibleWithin(
            driver, AppiumBy.id(homeId), java.time.Duration.ofSeconds(3))) {
      return true;
    }
    if (PageFactory.postRegistrationWelcomePage().isWelcomeVisible()) {
      return true;
    }
    return !WaitHelper.isVisibleWithin(driver, locators.emailField(), java.time.Duration.ofSeconds(2));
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