package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidStoreInformationLocators;
import com.mobile.automation.pages.common.locators.StoreInformationLocators;
import com.mobile.automation.pages.ios.locators.IosStoreInformationLocators;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;

public class StoreInformationPage extends BasePage {

  private final StoreInformationLocators locators;

  public StoreInformationPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidStoreInformationLocators();
          case IOS -> new IosStoreInformationLocators();
        };
  }

  public void waitForStoreInformationForm() {
    waitPresent(locators.storeLogoLabel());
    waitPresent(locators.storeNameField());
    waitPresent(locators.storeEmailField());
  }

  public boolean isDisplayed() {
    return WaitHelper.isPresentWithin(
        driver, locators.storeLogoLabel(), Duration.ofSeconds(5));
  }

  public void tapUpdateStorePicture() {
    if (WaitHelper.isPresentWithin(
        driver, locators.updateStorePictureButton(), Duration.ofSeconds(8))) {
      tapPresent(locators.updateStorePictureButton());
      return;
    }
    waitForStoreInformationForm();
  }
}