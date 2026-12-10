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

  private final HomeLocators locators;

  public HomePage(AppiumDriver driver, Platform platform) {
    super(driver);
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
    tap(locators.firstFeaturedProductCard());
  }
}