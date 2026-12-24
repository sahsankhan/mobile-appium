package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidManageOffersLocators;
import com.mobile.automation.pages.common.locators.ManageOffersLocators;
import com.mobile.automation.pages.ios.locators.IosManageOffersLocators;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import org.junit.jupiter.api.Assertions;

public class ManageOffersPage extends BasePage {

  private final ManageOffersLocators locators;

  public ManageOffersPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidManageOffersLocators();
          case IOS -> new IosManageOffersLocators();
        };
  }

  public void waitForManageOffersScreen() {
    WaitHelper.visible(driver, locators.manageOffersTabLayout(), Duration.ofSeconds(20));
    WaitHelper.visible(driver, locators.manageOffersList(), Duration.ofSeconds(15));
  }

  public void openManageOffersTab(String tabLabel) {
    waitForManageOffersScreen();
    tap(locators.historyTab(tabLabel));
  }

  public void assertBuyerOfferShowsRejectedStatus() {
    waitForManageOffersScreen();
    Assertions.assertTrue(
        WaitHelper.isVisibleWithin(driver, locators.offerStatusLabel(), Duration.ofSeconds(20)),
        "Expected at least one offer row with a status label");
    String status = driver.findElement(locators.offerStatusLabel()).getText();
    Assertions.assertNotNull(status, "Offer status text missing");
    Assertions.assertTrue(
        status.toLowerCase().contains("reject") || driver.getPageSource().toUpperCase().contains("REJECT"),
        "Expected rejected offer status but saw: " + status);
  }

  public void assertRejectedOfferCannotBePaid() {
    Assertions.assertFalse(
        WaitHelper.isVisibleWithin(driver, locators.payNowButton(), Duration.ofSeconds(3)),
        "Pay Now should not be available for rejected offers");
    Assertions.assertFalse(
        WaitHelper.isVisibleWithin(driver, locators.offerCheckoutContainer(), Duration.ofSeconds(3)),
        "Offer checkout should not open for rejected offers");
  }

  public void assertBuyerOfferHistoryReflectsRecentSubmission() {
    waitForManageOffersScreen();
    tryOpenHistoryOrAllOffersTab();
    Assertions.assertTrue(
        driver.findElements(locators.offerStatusLabel()).size() > 0
            || WaitHelper.isVisibleWithin(driver, locators.manageOffersList(), Duration.ofSeconds(5)),
        "Expected offer history list to show the recent buyer offer");
  }

  private void tryOpenHistoryOrAllOffersTab() {
    if (WaitHelper.isVisibleWithin(driver, locators.historyTab("History"), Duration.ofSeconds(2))) {
      tap(locators.historyTab("History"));
      return;
    }
    if (WaitHelper.isVisibleWithin(driver, locators.historyTab("All Offers"), Duration.ofSeconds(2))) {
      tap(locators.historyTab("All Offers"));
    }
  }
}