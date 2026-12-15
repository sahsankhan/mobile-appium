package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidHomeLocators;
import com.mobile.automation.pages.common.locators.HomeLocators;
import com.mobile.automation.pages.ios.locators.IosHomeLocators;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import org.openqa.selenium.By;

public class HomePage extends BasePage {

  private final Platform platform;
  private final HomeLocators locators;

  public HomePage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.platform = platform;
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidHomeLocators();
          case IOS -> new IosHomeLocators();
        };
  }

  public boolean isHomeScreenDisplayed() {
    return WaitHelper.isVisibleWithin(driver, locators.productSearchField(), Duration.ofSeconds(5));
  }

  public void waitForHomeScreen() {
    WaitHelper.visible(driver, locators.productSearchField());
  }

  public void openHamburgerMenu() {
    tap(locators.hamburgerMenuButton());
  }

  public void openBottomTabHome() {
    tap(locators.bottomNavHome());
    waitForHomeScreen();
  }

  public void openBottomTabAccount() {
    tap(locators.bottomNavAccount());
  }

  public void openBottomTabMoments() {
    tap(locators.bottomNavMoments());
  }

  public void openBottomTabLiveChat() {
    tap(locators.bottomNavLiveChat());
  }

  public void waitForBottomTabSelected(String label) {
    WaitHelper.visible(driver, locators.bottomNavSelectedLabel(label), Duration.ofSeconds(20));
  }

  public void waitForBottomNavigationBar() {
    WaitHelper.visible(driver, locators.bottomNavHome(), Duration.ofSeconds(15));
    WaitHelper.visible(driver, locators.bottomNavAccount(), Duration.ofSeconds(5));
  }

  public void openSiteTab(String label) {
    tap(locators.siteTabByLabel(label));
  }

  public void openPartnerCenterSiteTab() {
    openSiteTab("Partner Center");
  }

  public void dismissMomentRewardBannerIfPresent() {
    By close = org.openqa.selenium.By.id("com.bynfor.dev:id/imgCloseMoment");
    if (isVisible(close)) {
      tap(close);
    }
  }

  public void openFirstFeaturedProductFromHome() {
    waitForHomeScreen();
    dismissMomentRewardBannerIfPresent();
    scrollHomeProductGridIntoViewIfNeeded();
    tap(locators.firstFeaturedProductCard());
  }

  private void scrollHomeProductGridIntoViewIfNeeded() {
    if (platform != Platform.ANDROID) {
      return;
    }
    if (WaitHelper.isVisibleWithin(driver, locators.firstFeaturedProductCard(), Duration.ofSeconds(3))) {
      return;
    }
    driver.findElement(
        io.appium.java_client.AppiumBy.androidUIAutomator(
            "new UiScrollable(new UiSelector().resourceId(\"com.bynfor.dev:id/nestedScrollView\"))"
                + ".scrollIntoView(new UiSelector().resourceId(\"com.bynfor.dev:id/rvProduct\"));"));
    WaitHelper.visible(driver, locators.firstFeaturedProductCard(), Duration.ofSeconds(15));
  }

  public void openInstantBuyListingsFromHome() {
    waitForHomeScreen();
    dismissMomentRewardBannerIfPresent();
    scrollInstantBuyEntryIntoViewIfNeeded();
    tap(locators.instantBuyListingsEntry());
  }

  private void scrollInstantBuyEntryIntoViewIfNeeded() {
    if (platform == Platform.ANDROID
        && !WaitHelper.isVisibleWithin(driver, locators.instantBuyListingsEntry(), Duration.ofSeconds(2))) {
      driver.findElement(
          io.appium.java_client.AppiumBy.androidUIAutomator(
              "new UiScrollable(new UiSelector().resourceId(\"com.bynfor.dev:id/nestedScrollView\"))"
                  + ".scrollIntoView(new UiSelector().resourceId(\"com.bynfor.dev:id/tvBuyNow\"));"));
    }
    WaitHelper.visible(driver, locators.instantBuyListingsEntry(), Duration.ofSeconds(10));
  }

  public void openFirstInstantBuyProductFromListings() {
    tap(locators.firstInstantBuyProductTile());
  }

  public void openFirstPricedInstantBuyProduct() {
    openInstantBuyListingsFromHome();
    tap(locators.instantBuyPricedProductLabel());
  }

  public void openSecondPricedInstantBuyProductIfPresent() {
    openInstantBuyListingsFromHome();
    var priced = driver.findElements(locators.instantBuyPricedProductLabel());
    if (priced.size() >= 2) {
      priced.get(1).click();
    } else if (!priced.isEmpty()) {
      priced.get(0).click();
    } else {
      tap(locators.firstInstantBuyProductTile());
    }
  }

  public void openSealedBidSectionFromHome() {
    waitForHomeScreen();
    dismissMomentRewardBannerIfPresent();
    scrollInstantBuyEntryIntoViewIfNeeded();
    tap(locators.sealedBidEntry());
  }

  public void openToolbarShoppingCart() {
    tap(locators.toolbarShoppingCartButton());
  }

  public void openBestOfferListingAtIndex(int zeroBasedIndex) {
    waitForHomeScreen();
    dismissMomentRewardBannerIfPresent();
    scrollBestOfferSectionIntoViewIfNeeded();
    tap(locators.bestOfferProductAtIndex(zeroBasedIndex));
  }

  private void scrollBestOfferSectionIntoViewIfNeeded() {
    if (platform != Platform.ANDROID) {
      WaitHelper.visible(driver, locators.bestOfferHomeSection(), Duration.ofSeconds(10));
      return;
    }
    if (!WaitHelper.isVisibleWithin(driver, locators.bestOfferHomeSection(), Duration.ofSeconds(2))) {
      driver.findElement(
          io.appium.java_client.AppiumBy.androidUIAutomator(
              "new UiScrollable(new UiSelector().resourceId(\"com.bynfor.dev:id/nestedScrollView\"))"
                  + ".scrollIntoView(new UiSelector().resourceId(\"com.bynfor.dev:id/lnSimplified_bestOffer\"));"));
    }
    WaitHelper.visible(driver, locators.bestOfferHomeSection(), Duration.ofSeconds(15));
  }
}