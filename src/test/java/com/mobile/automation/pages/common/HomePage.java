package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidHomeLocators;
import com.mobile.automation.pages.common.locators.HomeLocators;
import com.mobile.automation.pages.ios.locators.IosHomeLocators;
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
    dismissIosBlockingAlerts();
    // Login is a modal over Home — Menu/Search stay in the tree; do not treat that as signed-in.
    if (isIosLoginOrTermsOverlayPresent()) {
      return false;
    }
    return WaitHelper.isPresentWithin(driver, locators.productSearchField(), Duration.ofSeconds(4))
        && WaitHelper.isPresentWithin(
            driver, locators.hamburgerMenuButton(), Duration.ofSeconds(2));
  }

  public void waitForHomeScreen() {
    dismissIosBlockingAlerts();
    if (platform == Platform.IOS) {
      WaitHelper.untilTrue(
          driver,
          d -> {
            dismissIosBlockingAlerts();
            if (isIosLoginOrTermsOverlayPresent()) {
              return false;
            }
            return WaitHelper.isPresentWithin(
                    d, locators.productSearchField(), Duration.ofSeconds(1))
                && WaitHelper.isPresentWithin(
                    d, locators.hamburgerMenuButton(), Duration.ofSeconds(1));
          },
          Duration.ofSeconds(75));
      return;
    }
    WaitHelper.visible(driver, locators.productSearchField());
  }

  public void openHamburgerMenu() {
    dismissIosBlockingAlerts();
    if (isIosLoginOrTermsOverlayPresent()) {
      throw new IllegalStateException(
          "Cannot open drawer — login/terms overlay is showing (not signed-in home)");
    }
    // Menu toggles the drawer — never tap again if Setting is already showing.
    if (WaitHelper.isPresentWithin(
        driver, AppiumBy.accessibilityId("Setting"), Duration.ofSeconds(2))) {
      return;
    }
    for (int attempt = 0; attempt < 3; attempt++) {
      dismissIosBlockingAlerts();
      if (isIosLoginOrTermsOverlayPresent()) {
        throw new IllegalStateException(
            "Cannot open drawer — login/terms overlay appeared while opening Menu");
      }
      if (!WaitHelper.isPresentWithin(
          driver, locators.hamburgerMenuButton(), Duration.ofSeconds(5))) {
        continue;
      }
      tapIosOrClick(
          WaitHelper.present(driver, locators.hamburgerMenuButton(), Duration.ofSeconds(5)));
      if (WaitHelper.isPresentWithin(
          driver, AppiumBy.accessibilityId("Setting"), Duration.ofSeconds(4))) {
        return;
      }
    }
    throw new IllegalStateException(
        "Drawer Menu not available — check target/screenshots (often still on login)");
  }

  /** Close the left drawer when it is open (Setting visible). Safe no-op otherwise. */
  public void closeHamburgerMenuIfOpen() {
    dismissIosBlockingAlerts();
    if (!WaitHelper.isPresentWithin(
        driver, AppiumBy.accessibilityId("Setting"), Duration.ofSeconds(1))) {
      return;
    }
    if (WaitHelper.isPresentWithin(
        driver, locators.hamburgerMenuButton(), Duration.ofSeconds(3))) {
      tapPresent(locators.hamburgerMenuButton(), Duration.ofSeconds(3));
    }
    WaitHelper.untilTrue(
        driver,
        d ->
            !WaitHelper.isPresentWithin(
                d, AppiumBy.accessibilityId("Setting"), Duration.ofSeconds(1)),
        Duration.ofSeconds(8));
  }

  public void openBottomTabHome() {
    tap(locators.bottomNavHome());
    waitForHomeScreen();
  }

  public void openBottomTabAccount() {
    tap(locators.bottomNavAccount());
    dismissIosBlockingAlerts();
  }

  public void openBottomTabMoments() {
    tap(locators.bottomNavMoments());
    dismissIosBlockingAlerts();
  }

  public void openBottomTabLiveChat() {
    tap(locators.bottomNavLiveChat());
    dismissIosBlockingAlerts();
  }

  public void waitForBottomTabSelected(String label) {
    dismissIosBlockingAlerts();
    WaitHelper.present(driver, locators.bottomNavSelectedLabel(label), Duration.ofSeconds(20));
  }

  public void waitForBottomNavigationBar() {
    dismissIosBlockingAlerts();
    WaitHelper.present(driver, locators.bottomNavHome(), Duration.ofSeconds(15));
    WaitHelper.present(driver, locators.bottomNavAccount(), Duration.ofSeconds(5));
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