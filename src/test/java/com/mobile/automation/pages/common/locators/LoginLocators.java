package com.mobile.automation.pages.common.locators;

import org.openqa.selenium.By;

/** Bynfor login screen — platform-specific IDs in android/ios locator classes. */
public interface LoginLocators {

  By emailField();

  By passwordField();

  By signInButton();

  By forgotCredentialsLink();

  By registerLink();
}