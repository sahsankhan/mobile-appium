package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.AccountProfileLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosAccountProfileLocators implements AccountProfileLocators {

  @Override
  public By usernameField() {
    return AppiumBy.iOSNsPredicateString("name CONTAINS 'User_Name'");
  }

  @Override
  public By screenTitle() {
    return AppiumBy.iOSNsPredicateString("label == 'Account'");
  }

  @Override
  public By phoneNumberField() {
    return AppiumBy.iOSNsPredicateString("name CONTAINS 'Phone'");
  }

  @Override
  public By sendOtpButton() {
    return AppiumBy.iOSNsPredicateString("label == 'Send OTP'");
  }

  @Override
  public By memberSinceLabel() {
    return AppiumBy.iOSNsPredicateString("name CONTAINS 'txt_Member'");
  }
}