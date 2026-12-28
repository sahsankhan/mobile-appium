package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidHomeLocators;
import com.mobile.automation.pages.common.locators.HomeLocators;
import com.mobile.automation.pages.ios.locators.IosHomeLocators;
import com.mobile.automation.utils.BlockingDialogHelper;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumBy;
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
    BlockingDialogHelper.dismissAnrIfPresent(driver);
    return WaitHelper.isVisibleWithin(driver, locators.productSearchField(), Duration.ofSeconds(5))
        || WaitHelper.isVisibleWithin(driver, locators.bottomNavHome(), Duration.ofSeconds(2));
  }

  public void waitForHomeScreen() {
    BlockingDialogHelper.dismissAnrIfPresent(driver);
    boolean ready =
        WaitHelper.waitForAnyVisible(
            driver,
            Duration.ofSeconds(60),
            locators.productSearchField(),
            locators.bottomNavHome());
    if (!ready) {
      WaitHelper.visible(driver, locators.productSearchField());
    }
  }

  public void openHamburgerMenu() {
    BlockingDialogHelper.dismissAnrIfPresent(driver);
    WaitHelper.clickableAny(
            driver,
            Duration.ofSeconds(60),
            locators.hamburgerMenuButton(),
            AppiumBy.id("com.bynfor.dev:id/imgMenu"),
            AppiumBy.accessibilityId("Open navigation drawer"),
            AppiumBy.accessibilityId("Bynfor"))
        .click();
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
    By entry =
        WaitHelper.firstVisibleLocator(
                driver,
                Duration.ofSeconds(8),
                locators.instantBuyListingsEntry(),
                locators.instantBuySectionHeading())
            .orElse(locators.instantBuySectionHeading());
    tap(entry);
  }

  private void scrollInstantBuyEntryIntoViewIfNeeded() {
    if (platform != Platform.ANDROID) {
      WaitHelper.visible(driver, locators.instantBuySectionHeading(), Duration.ofSeconds(10));
      return;
    }
    if (WaitHelper.isVisibleWithin(driver, locators.instantBuyListingsEntry(), Duration.ofSeconds(2))
        || WaitHelper.isVisibleWithin(driver, locators.instantBuySectionHeading(), Duration.ofSeconds(2))) {
      return;
    }
    try {
      driver.findElement(
          AppiumBy.androidUIAutomator(
              "new UiScrollable(new UiSelector().resourceId(\"com.bynfor.dev:id/nestedScrollView\"))"
                  + ".scrollIntoView(new UiSelector().textContains(\"INSTANT BUY\"));"));
    } catch (Exception ignored) {
      driver.findElement(
          AppiumBy.androidUIAutomator(
              "new UiScrollable(new UiSelector().scrollable(true))"
                  + ".scrollIntoView(new UiSelector().textContains(\"INSTANT BUY\"));"));
    }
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
    BlockingDialogHelper.dismissAnrIfPresent(driver);
    WaitHelper.clickableAny(
            driver,
            Duration.ofSeconds(30),
            locators.toolbarShoppingCartButton(),
            AppiumBy.accessibilityId("Cart"),
            AppiumBy.accessibilityId("Shopping Cart"))
        .click();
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
    if (WaitHelper.isVisibleWithin(driver, locators.bestOfferHomeSection(), Duration.ofSeconds(2))
        || WaitHelper.isVisibleWithin(driver, locators.offerSectionHeading(), Duration.ofSeconds(2))) {
      return;
    }
    try {
      driver.findElement(
          AppiumBy.androidUIAutomator(
              "new UiScrollable(new UiSelector().resourceId(\"com.bynfor.dev:id/nestedScrollView\"))"
                  + ".scrollIntoView(new UiSelector().textContains(\"OFFER\"));"));
    } catch (Exception ignored) {
      driver.findElement(
          AppiumBy.androidUIAutomator(
              "new UiScrollable(new UiSelector().scrollable(true))"
                  + ".scrollIntoView(new UiSelector().textContains(\"OFFER\"));"));
    }
    WaitHelper.visible(driver, locators.bestOfferHomeSection(), Duration.ofSeconds(15));
  }
}