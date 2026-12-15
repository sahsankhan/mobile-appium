package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidPurchaseHistoryLocators;
import com.mobile.automation.pages.common.locators.PurchaseHistoryLocators;
import com.mobile.automation.pages.ios.locators.IosPurchaseHistoryLocators;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import org.junit.jupiter.api.Assertions;

public class PurchaseHistoryPage extends BasePage {

  private final PurchaseHistoryLocators locators;

  public PurchaseHistoryPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidPurchaseHistoryLocators();
          case IOS -> new IosPurchaseHistoryLocators();
        };
  }

  public void waitForPurchaseHistoryScreen() {
    WaitHelper.visible(driver, locators.screenTitle(), Duration.ofSeconds(20));
    WaitHelper.visible(driver, locators.statusTabStrip());
  }

  public void assertPurchaseHistoryStatusTabsVisible() {
    waitForPurchaseHistoryScreen();
    for (String tab : new String[] {"ORDERS", "RETURNS", "CANCELLED"}) {
      Assertions.assertTrue(
          WaitHelper.isVisibleWithin(driver, locators.statusTab(tab), Duration.ofSeconds(5)),
          "Expected purchase history tab: " + tab);
    }
    WaitHelper.visible(driver, locators.ordersViewPager());
  }

  public void openStatusTab(String label) {
    waitForPurchaseHistoryScreen();
    tap(locators.statusTab(label));
  }

  public void assertOrdersTabShowsAtLeastOnePaidOrder() {
    openStatusTab("ORDERS");
    Assertions.assertFalse(
        isVisible(locators.emptyStateMessage()),
        "Expected at least one paid order in purchase history ORDERS tab after checkout");
  }
}