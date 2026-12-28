package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidDrawerLocators;
import com.mobile.automation.pages.common.locators.DrawerLocators;
import com.mobile.automation.pages.ios.locators.IosDrawerLocators;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import org.openqa.selenium.By;

public class DrawerPage extends BasePage {

  private final Platform platform;
  private final DrawerLocators locators;

  public DrawerPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.platform = platform;
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidDrawerLocators();
          case IOS -> new IosDrawerLocators();
        };
  }

  public void waitForDrawer() {
    WaitHelper.visible(driver, locators.drawerUserName());
  }

  public void openSettings() {
    waitForDrawer();
    tap(locators.settingsEntry());
  }

  public void tapLogOut() {
    waitForDrawer();
    scrollLogOutIntoView();
    By row =
        WaitHelper.firstVisibleLocator(
                driver, Duration.ofSeconds(5), locators.logOutRow(), locators.logOutLabel())
            .orElse(locators.logOutLabel());
    tap(row);
  }

  public void expandDrawerCategory(String categoryTitle) {
    waitForDrawer();
    scrollDrawerTitleIntoView(categoryTitle);
    tap(locators.drawerCategoryTitle(categoryTitle));
  }

  public void openDrawerExpandedItem(String itemLabel) {
    scrollDrawerItemIntoView(itemLabel);
    tap(locators.drawerExpandedItem(itemLabel));
  }

  /** Android Execution MOB-RR-004: Drawer → Seller Area → Store Information. */
  public void openSellerStoreInformation() {
    expandDrawerCategory("Seller Area");
    openDrawerExpandedItem("Store Information");
  }

  public void openMyListing() {
    expandDrawerCategory("Seller Area");
    openDrawerExpandedItem("My Listing");
  }

  public void openPartnershipProgramsItem(String expandedItemLabel) {
    expandDrawerCategory("Partnership Programs");
    openDrawerExpandedItem(expandedItemLabel);
  }

  public void openMyShoppingPurchaseHistory() {
    expandDrawerCategory("My Shopping");
    openDrawerExpandedItem("Purchase History");
  }

  public void openMyShoppingBidsOffers() {
    expandDrawerCategory("My Shopping");
    openDrawerExpandedItem("Bids/Offers");
  }

  public void openWalletFromDrawer() {
    expandDrawerCategory("Wallet");
  }

  public void openMyWalletFromDrawer() {
    expandDrawerCategory("Wallet");
    openDrawerExpandedItem("My Wallet");
  }

  public void openEarningIssuesFromDrawer() {
    expandDrawerCategory("Wallet");
    openDrawerExpandedItem("Earning Issues");
  }

  private void scrollDrawerTitleIntoView(String title) {
    if (platform != Platform.ANDROID) {
      WaitHelper.visible(driver, locators.drawerCategoryTitle(title), Duration.ofSeconds(15));
      return;
    }
    By target = locators.drawerCategoryTitle(title);
    if (!WaitHelper.isVisibleWithin(driver, target, Duration.ofSeconds(2))) {
      driver.findElement(
          AppiumBy.androidUIAutomator(
              "new UiScrollable(new UiSelector().resourceId(\"com.bynfor.dev:id/rv_category\"))"
                  + ".scrollIntoView(new UiSelector().resourceId(\"com.bynfor.dev:id/listTitle\")"
                  + ".text(\""
                  + title.replace("\"", "\\\"")
                  + "\"));"));
    }
    WaitHelper.visible(driver, target, Duration.ofSeconds(15));
  }

  private void scrollDrawerItemIntoView(String label) {
    if (platform != Platform.ANDROID) {
      WaitHelper.visible(driver, locators.drawerExpandedItem(label), Duration.ofSeconds(15));
      return;
    }
    By target = locators.drawerExpandedItem(label);
    if (!WaitHelper.isVisibleWithin(driver, target, Duration.ofSeconds(2))) {
      driver.findElement(
          AppiumBy.androidUIAutomator(
              "new UiScrollable(new UiSelector().resourceId(\"com.bynfor.dev:id/rv_category\"))"
                  + ".scrollIntoView(new UiSelector().resourceId(\"com.bynfor.dev:id/expandedListItem\")"
                  + ".text(\""
                  + label.replace("\"", "\\\"")
                  + "\"));"));
    }
    WaitHelper.visible(driver, target, Duration.ofSeconds(15));
  }

  private void scrollLogOutIntoView() {
    if (platform != Platform.ANDROID) {
      WaitHelper.waitForAnyVisible(
          driver, Duration.ofSeconds(15), locators.logOutRow(), locators.logOutLabel());
      return;
    }
    if (WaitHelper.isVisibleWithin(driver, locators.logOutRow(), Duration.ofSeconds(2))
        || WaitHelper.isVisibleWithin(driver, locators.logOutLabel(), Duration.ofSeconds(2))) {
      return;
    }
    try {
      driver.findElement(
          AppiumBy.androidUIAutomator(
              "new UiScrollable(new UiSelector().resourceId(\"com.bynfor.dev:id/rv_category\"))"
                  + ".scrollIntoView(new UiSelector().textContains(\"Log Out\"));"));
    } catch (Exception ignored) {
      try {
        driver.findElement(
            AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true))"
                    + ".scrollIntoView(new UiSelector().resourceId(\"com.bynfor.dev:id/llLogOut\"));"));
      } catch (Exception stillMissing) {
        driver.findElement(
            AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true))"
                    + ".scrollIntoView(new UiSelector().textContains(\"Log Out\"));"));
      }
    }
    WaitHelper.waitForAnyVisible(
        driver, Duration.ofSeconds(15), locators.logOutRow(), locators.logOutLabel());
  }
}