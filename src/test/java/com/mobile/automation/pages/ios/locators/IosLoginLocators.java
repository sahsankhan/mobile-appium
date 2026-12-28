package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.LoginLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

/**
 * iOS Bynfor login — captured from Bynfor DEV.app on iPhone 17 Simulator (XCUITest page source).
 *
 * <p>Text fields have no accessibility id. MCP (iPhone 17): {@code placeholderValue} stays after
 * typing. Invalid-login alert sets {@code visible=false} on the field, so wait with presence.
 */
public class IosLoginLocators implements LoginLocators {

  @Override
  public By emailField() {
    return AppiumBy.iOSNsPredicateString(
        "type == 'XCUIElementTypeTextField' AND placeholderValue == 'Enter Username / Email'");
  }

  @Override
  public By passwordField() {
    return AppiumBy.iOSNsPredicateString(
        "type == 'XCUIElementTypeSecureTextField' AND placeholderValue == 'Enter Password'");
  }

  @Override
  public By signInButton() {
    return AppiumBy.accessibilityId("Login");
  }

  @Override
  public By forgotCredentialsLink() {
    // XCUITest often reports this StaticText as visible=0 even when it is on screen.
    return AppiumBy.iOSNsPredicateString("name == 'Forgot Username or Password?'");
  }

  @Override
  public By registerLink() {
    return AppiumBy.accessibilityId("Register");
  }
}
