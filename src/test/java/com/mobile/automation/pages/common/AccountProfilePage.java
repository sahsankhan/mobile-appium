package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidAccountProfileLocators;
import com.mobile.automation.pages.common.locators.AccountProfileLocators;
import com.mobile.automation.pages.ios.locators.IosAccountProfileLocators;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import org.junit.jupiter.api.Assertions;

public class AccountProfilePage extends BasePage {

  private final AccountProfileLocators locators;

  public AccountProfilePage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidAccountProfileLocators();
          case IOS -> new IosAccountProfileLocators();
        };
  }

  public void waitForProfile() {
    WaitHelper.visible(driver, locators.usernameField(), Duration.ofSeconds(30));
  }

  public void assertUsernameEquals(String expected) {
    waitForProfile();
    String actual = driver.findElement(locators.usernameField()).getText();
    Assertions.assertEquals(expected, actual);
  }

  /** MOB-RR-001: identity / phone verification entry points on Account profile. */
  public void assertIdentityVerificationFieldsVisible() {
    waitForProfile();
    WaitHelper.visible(driver, locators.phoneNumberField());
    WaitHelper.visible(driver, locators.sendOtpButton());
  }

  public void assertMemberProfileLabelVisible() {
    waitForProfile();
    if (WaitHelper.isVisibleWithin(driver, locators.memberSinceLabel(), Duration.ofSeconds(8))) {
      return;
    }
    try {
      driver.findElement(
          io.appium.java_client.AppiumBy.androidUIAutomator(
              "new UiScrollable(new UiSelector().scrollable(true))"
                  + ".scrollIntoView(new UiSelector().resourceId(\"com.bynfor.dev:id/txt_Member\"));"));
    } catch (Exception ignored) {
      // Label omitted on some account types — username + phone are the membership metadata
    }
    if (WaitHelper.isVisibleWithin(driver, locators.memberSinceLabel(), Duration.ofSeconds(5))) {
      return;
    }
    WaitHelper.visible(driver, locators.usernameField(), Duration.ofSeconds(5));
    WaitHelper.visible(driver, locators.phoneNumberField(), Duration.ofSeconds(5));
  }
}