package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidBuyerShippingProfileLocators;
import com.mobile.automation.pages.common.locators.BuyerShippingProfileLocators;
import com.mobile.automation.pages.ios.locators.IosBuyerShippingProfileLocators;
import com.mobile.automation.utils.BuyerOtpSupport;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;

public class BuyerShippingProfilePage extends BasePage {

  private final Platform platform;
  private final BuyerShippingProfileLocators locators;

  public BuyerShippingProfilePage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.platform = platform;
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidBuyerShippingProfileLocators();
          case IOS -> new IosBuyerShippingProfileLocators();
        };
  }

  public void completeMinimalShippingProfileIfPrompted() {
    if (!WaitHelper.isVisibleWithin(driver, locators.updateInfoTitle(), Duration.ofSeconds(4))) {
      return;
    }
    fillMinimalShippingFields();
    new PhoneVerificationPage(driver, platform).verifyPhoneOnProfileFormIfRequired();
    dismissKeyboardIfPresent();
    tap(locators.submitUpdateButton());
    new IdentityVerificationPage(driver, platform).completeIfDisplayed();
    if (WaitHelper.isVisibleWithin(driver, locators.updateInfoTitle(), Duration.ofSeconds(3))) {
      new PhoneVerificationPage(driver, platform).verifyPhoneOnProfileFormIfRequired();
      tap(locators.submitUpdateButton());
      new IdentityVerificationPage(driver, platform).completeIfDisplayed();
    }
    WaitHelper.gone(
        driver,
        locators.updateInfoTitle(),
        Duration.ofSeconds(30));
    BuyerOtpSupport.rememberPhoneForCurrentAccount(BuyerOtpSupport.configuredPhone());
    BuyerOtpSupport.markCheckoutProfileCompleteForCurrentAccount();
  }

  /** Sheet precondition: buyer address + verified phone for checkout (Update Info gate). */
  public void ensureCheckoutProfileComplete() {
    if (!WaitHelper.isVisibleWithin(driver, locators.updateInfoTitle(), Duration.ofSeconds(5))) {
      return;
    }
    completeMinimalShippingProfileIfPrompted();
  }

  private void fillMinimalShippingFields() {
    type(locators.firstNameField(), "Auto");
    type(locators.lastNameField(), "Buyer");
    type(locators.addressField(), "123 QA Test Street");
    type(locators.cityField(), "New York");
    type(locators.postalCodeField(), "10001");
  }

  public void dismissUpdateInfoIfPresent() {
    if (WaitHelper.isVisibleWithin(driver, locators.closeButton(), Duration.ofSeconds(3))) {
      tap(locators.closeButton());
    }
  }

  public void updateShippingCityIfPrompted(String city) {
    if (!WaitHelper.isVisibleWithin(driver, locators.cityField(), Duration.ofSeconds(5))) {
      return;
    }
    type(locators.cityField(), city);
    dismissKeyboardIfPresent();
    tap(locators.submitUpdateButton());
  }

  public void assertShippingProfileFormVisible() {
    WaitHelper.visible(driver, locators.addressField(), Duration.ofSeconds(15));
    WaitHelper.visible(driver, locators.cityField());
  }
}