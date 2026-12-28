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
import org.openqa.selenium.WebElement;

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
    dismissIosBlockingAlerts();
    WaitHelper.present(driver, locators.drawerUserName());
  }

  public void openSettings() {
    waitForDrawer();
    if (platform == Platform.IOS) {
      tapIosElement(WaitHelper.present(driver, locators.settingsEntry(), Duration.ofSeconds(8)));
      return;
    }
    tap(locators.settingsEntry());
  }

  public void tapLogOut() {
    waitForDrawer();
    scrollLogOutIntoView();
    if (platform == Platform.IOS) {
      tapIosElement(WaitHelper.present(driver, locators.logOutRow()));
      return;
    }
    By row =
        WaitHelper.firstVisibleLocator(
                driver, Duration.ofSeconds(5), locators.logOutRow(), locators.logOutLabel())
            .orElse(locators.logOutLabel());
    tap(row);
  }

  public void expandDrawerCategory(String categoryTitle) {
    if (platform != Platform.IOS) {
      waitForDrawer();
      scrollDrawerTitleIntoView(categoryTitle);
      tap(locators.drawerCategoryTitle(categoryTitle));
      return;
    }
    By target = locators.drawerCategoryTitle(categoryTitle);
    for (int attempt = 0; attempt < 5; attempt++) {
      // Outage modal ("Our system is having trouble") covers Home and closes the drawer.
      dismissIosBlockingAlerts();
      ensureDrawerReadyForSellerNav();
      if (!WaitHelper.isPresentWithin(driver, target, Duration.ofSeconds(2))) {
        swipeIosDrawerTowardLogOut();
        continue;
      }
      if (!isIosLocatorOnScreen(target)) {
        swipeIosDrawerTowardLogOut();
        if (!isIosLocatorOnScreen(target)) {
          continue;
        }
      }
      tapIosDrawerRow(categoryTitle, target);
      return;
    }
    dumpIosDrawerDebug(categoryTitle);
    throw new IllegalStateException(
        "Drawer category not on screen: "
            + categoryTitle
            + " (often the outage dialog or a closed drawer — see target/screenshots)");
  }

  public void openDrawerExpandedItem(String itemLabel) {
    scrollDrawerItemIntoView(itemLabel);
    tapIosOrClick(WaitHelper.present(driver, locators.drawerExpandedItem(itemLabel)));
  }

  private void tapIosDrawerRow(String name, By fallback) {
    if (platform != Platform.IOS) {
      tap(fallback);
      return;
    }
    By innerButton =
        AppiumBy.iOSClassChain(
            "**/XCUIElementTypeOther[`name == \""
                + name.replace("\"", "\\\"")
                + "\"`]/**/XCUIElementTypeButton");
    if (WaitHelper.isPresentWithin(driver, innerButton, Duration.ofSeconds(2))) {
      WebElement button = WaitHelper.present(driver, innerButton, Duration.ofSeconds(4));
      tapIosElement(button);
      return;
    }
    tapIosElement(WaitHelper.present(driver, fallback, Duration.ofSeconds(4)));
  }

  private void tapIosElement(WebElement element) {
    tapIosOrClick(element);
  }

  /** MOB-RR-004: Drawer → Seller Area (Android) / Selling Area (iOS) → Store Information. */
  public void openSellerStoreInformation() {
    ensureDrawerReadyForSellerNav();
    expandDrawerCategory(sellerAreaTitle());
    openDrawerExpandedItem("Store Information");
  }

  public void openMyListing() {
    ensureDrawerReadyForSellerNav();
    expandDrawerCategory(sellerAreaTitle());
    openDrawerExpandedItem("My Listing");
  }

  /** Backend outage modal can close the drawer mid-flow — dismiss and reopen Setting. */
  private void ensureDrawerReadyForSellerNav() {
    dismissIosBlockingAlerts();
    if (platform == Platform.IOS
        && !WaitHelper.isPresentWithin(
            driver, AppiumBy.accessibilityId("Setting"), Duration.ofSeconds(2))) {
      tapPresent(AppiumBy.accessibilityId("Menu"), Duration.ofSeconds(5));
      WaitHelper.present(driver, AppiumBy.accessibilityId("Setting"), Duration.ofSeconds(10));
    }
    waitForDrawer();
  }

  private String sellerAreaTitle() {
    if (platform != Platform.IOS) {
      return "Seller Area";
    }
    // Live label has been "Selling Area"; keep Seller Area as fallback for older builds.
    if (WaitHelper.isPresentWithin(
            driver,
            AppiumBy.iOSNsPredicateString("name == 'Selling Area'"),
            Duration.ofSeconds(1))
        || !WaitHelper.isPresentWithin(
            driver,
            AppiumBy.iOSNsPredicateString("name == 'Seller Area'"),
            Duration.ofSeconds(1))) {
      return "Selling Area";
    }
    return "Seller Area";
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
      By target = locators.drawerCategoryTitle(title);
      By anyNamed =
          AppiumBy.iOSNsPredicateString("name == '" + title.replace("'", "\\'") + "'");
      ensureDrawerReadyForSellerNav();
      if (WaitHelper.isPresentWithin(driver, anyNamed, Duration.ofSeconds(2))) {
        if (!isIosLocatorOnScreen(anyNamed)) {
          scrollIosNameIntoView(title);
        }
        return;
      }
      dumpIosDrawerDebug(title + " (before scroll, Setting should be open)");
      for (int i = 0; i < 10; i++) {
        dismissIosBlockingAlerts();
        if (WaitHelper.isPresentWithin(driver, anyNamed, Duration.ofSeconds(1))) {
          if (isIosLocatorOnScreen(anyNamed)) {
            return;
          }
          scrollIosNameIntoView(title);
          return;
        }
        if (!WaitHelper.isPresentWithin(
            driver, AppiumBy.accessibilityId("Setting"), Duration.ofSeconds(1))) {
          ensureDrawerReadyForSellerNav();
        }
        swipeIosDrawerTowardLogOut();
      }
      if (!WaitHelper.isPresentWithin(driver, anyNamed, Duration.ofSeconds(3))) {
        dumpIosDrawerDebug(title);
      }
      WaitHelper.present(driver, target, Duration.ofSeconds(12));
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
    if (platform == Platform.IOS) {
      WaitHelper.present(driver, locators.drawerExpandedItem(label));
      if (!isIosLocatorOnScreen(locators.drawerExpandedItem(label))) {
        for (int i = 0; i < 6; i++) {
          if (isIosLocatorOnScreen(locators.drawerExpandedItem(label))) {
            return;
          }
          swipeIosDrawerTowardLogOut();
        }
      }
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
      for (int i = 0; i < 8; i++) {
        ensureDrawerReadyForSellerNav();
        if (isIosLogOutOnScreen()) {
          return;
        }
        swipeIosDrawerTowardLogOut();
      }
      WaitHelper.present(driver, locators.logOutRow());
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

  private boolean isIosLocatorOnScreen(By locator) {
    try {
      WebElement row = driver.findElement(locator);
      int y = row.getRect().getY();
      int height = row.getRect().getHeight();
      int screenHeight = driver.manage().window().getSize().getHeight();
      // MCP: Selling Area starts at y=872 on an 874-high screen — treat a sliver as off-screen.
      return y > 80 && y + Math.min(height, 24) < screenHeight - 8 && y < screenHeight - 40;
    } catch (Exception e) {
      return false;
    }
  }

  private boolean isIosLogOutOnScreen() {
    try {
      WebElement row = driver.findElement(locators.logOutRow());
      int y = row.getRect().getY();
      int height = row.getRect().getHeight();
      int screenHeight = driver.manage().window().getSize().getHeight();
      // MCP: after one drawer-table scroll, Log Out sits at y=780 and is hittable.
      return y > 80 && y + Math.min(height, 24) < screenHeight - 8;
    } catch (Exception e) {
      return false;
    }
  }

  private void dumpIosDrawerDebug(String missingTitle) {
    try {
      String src = driver.getPageSource();
      java.nio.file.Path out =
          java.nio.file.Path.of("target", "screenshots", "ios-drawer-debug-source.xml");
      java.nio.file.Files.createDirectories(out.getParent());
      java.nio.file.Files.writeString(out, src);
      System.err.println(
          "[DrawerPage] Missing '"
              + missingTitle
              + "'. Setting present="
              + !driver.findElements(AppiumBy.accessibilityId("Setting")).isEmpty()
              + " source="
              + out.toAbsolutePath());
    } catch (Exception e) {
      System.err.println("[DrawerPage] debug dump failed: " + e.getMessage());
    }
  }

  private void scrollIosNameIntoView(String name) {
    swipeIosDrawerTowardLogOut();
  }

  /**
   * Scroll the left drawer table only. A screen drag (even at x=80) dismisses this drawer and
   * the next lookup runs against Home, which has no Selling Area.
   */
  private void swipeIosDrawerTowardLogOut() {
    try {
      WebElement drawer = null;
      for (WebElement table : driver.findElements(AppiumBy.className("XCUIElementTypeTable"))) {
        int width = table.getRect().getWidth();
        if (width > 200 && width <= 360) {
          drawer = table;
          break;
        }
      }
      if (drawer == null) {
        return;
      }
      String id = ((org.openqa.selenium.remote.RemoteWebElement) drawer).getId();
      driver.executeScript(
          "mobile: scroll", java.util.Map.of("elementId", id, "direction", "down"));
    } catch (Exception ignored) {
      // Leave the drawer open. A fallback screen swipe closes it.
    }
  }
}