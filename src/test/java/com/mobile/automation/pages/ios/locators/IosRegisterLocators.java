package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.RegisterLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

/**
 * iOS register — placeholder until accessibility IDs exist.
 *
 * <p>FLAKY (tier 5): label predicates.
 */
public class IosRegisterLocators implements RegisterLocators {

  @Override
  public By screenTitle() {
    return flakyLabelContains("Create Account");
  }

  @Override
  public By closeButton() {
    return flakyLabelContains("Close");
  }

  @Override
  public By individualAccountTab() {
    return flakyLabelContains("Individual account");
  }

  @Override
  public By businessAccountTab() {
    return flakyLabelContains("Business entity account");
  }

  @Override
  public By preferredUsernameField() {
    return flakyLabelContains("Username");
  }

  @Override
  public By emailField() {
    return flakyLabelContains("Email");
  }

  @Override
  public By passwordField() {
    return flakyLabelContains("Password");
  }

  @Override
  public By confirmPasswordField() {
    return flakyLabelContains("Confirm Password");
  }

  @Override
  public By registerSubmitButton() {
    return flakyLabelContains("Register");
  }

  @Override
  public By termsAndConditionsCheckbox() {
    return flakyLabelContains("I Agree with Term and Conditions");
  }

  @Override
  public By captchaInputField() {
    return flakyLabelContains("Enter the above text");
  }

  @Override
  public By captchaImageView() {
    // FLAKY: tier 5 — replace when iOS exposes captcha accessibility id.
    return flakyLabelContains("captcha");
  }

  @Override
  public By captchaRefreshButton() {
    return flakyLabelContains("Refresh captcha");
  }

  @Override
  public By snackbarMessage() {
    // FLAKY: tier 5
    return flakyLabelContains("already");
  }

  @Override
  public By emailFieldInlineError() {
    return flakyLabelContains("already");
  }

  private static By flakyLabelContains(String text) {
    String escaped = text.replace("'", "\\'");
    return AppiumBy.iOSNsPredicateString(
        "label CONTAINS[c] '" + escaped + "' OR name CONTAINS[c] '" + escaped + "'");
  }
}