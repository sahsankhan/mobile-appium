package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.LoginLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

/**
 * iOS Bynfor login — placeholder until accessibility IDs exist on the iOS build.
 *
 * <p>FLAKY (tier 5): partial label predicates break with locale/copy changes. Replace each method
 * with {@code AppiumBy.accessibilityId("…")} when the app team exposes identifiers.
 */
public class IosLoginLocators implements LoginLocators {

  @Override
  public By emailField() {
    return flakyLabelContains("Username/Email");
  }

  @Override
  public By passwordField() {
    return flakyLabelContains("Enter Password");
  }

  @Override
  public By signInButton() {
    return flakyLabelContains("Sign in");
  }

  @Override
  public By forgotCredentialsLink() {
    return flakyLabelContains("Forgot Username or Password");
  }

  @Override
  public By registerLink() {
    return flakyLabelContains("Register");
  }

  // FLAKY: tier 5 — do not copy to new screens; use accessibility id from iOS build.
  private static By flakyLabelContains(String text) {
    String escaped = text.replace("'", "\\'");
    return AppiumBy.iOSNsPredicateString(
        "label CONTAINS[c] '" + escaped + "' OR name CONTAINS[c] '" + escaped + "'");
  }
}