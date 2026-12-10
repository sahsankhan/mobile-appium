package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.PostRegistrationWelcomeLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosPostRegistrationWelcomeLocators implements PostRegistrationWelcomeLocators {

  @Override
  public By continueButtonResourceId() {
    return AppiumBy.iOSNsPredicateString("name == 'btn_continue'");
  }

  @Override
  public By continueByVisibleText() {
    return AppiumBy.iOSNsPredicateString("label == 'Continue' OR name == 'Continue'");
  }

  @Override
  public By welcomeSuccessMessage() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'successfully created'");
  }

  @Override
  public By welcomeTitle() {
    return AppiumBy.iOSNsPredicateString("label == 'Welcome'");
  }

  @Override
  public By closeButton() {
    return AppiumBy.iOSNsPredicateString("label == 'Close' OR name == 'close'");
  }
}