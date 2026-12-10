package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidMyListingLocators;
import com.mobile.automation.pages.common.locators.MyListingLocators;
import com.mobile.automation.pages.ios.locators.IosMyListingLocators;
import io.appium.java_client.AppiumDriver;

public class MyListingPage extends BasePage {

  private final MyListingLocators locators;

  public MyListingPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidMyListingLocators();
          case IOS -> new IosMyListingLocators();
        };
  }

  public void waitForMyListingScreen() {
    waitVisible(locators.listingTabs());
    waitVisible(locators.addListingFab());
  }

  public void tapAddListing() {
    tap(locators.addListingFab());
  }
}