package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidStoreInformationLocators;
import com.mobile.automation.pages.common.locators.StoreInformationLocators;
import com.mobile.automation.pages.ios.locators.IosStoreInformationLocators;
import io.appium.java_client.AppiumDriver;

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
    waitVisible(locators.storeLogoLabel());
    waitVisible(locators.storeNameField());
    waitVisible(locators.storeEmailField());
  }

  public void tapUpdateStorePicture() {
    tap(locators.updateStorePictureButton());
  }
}