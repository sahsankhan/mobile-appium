package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidShoppingCartLocators;
import com.mobile.automation.pages.common.locators.ShoppingCartLocators;
import com.mobile.automation.pages.ios.locators.IosShoppingCartLocators;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import org.junit.jupiter.api.Assertions;

public class ShoppingCartPage extends BasePage {

  private final Platform platform;
  private final ShoppingCartLocators locators;

  public ShoppingCartPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.platform = platform;
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidShoppingCartLocators();
          case IOS -> new IosShoppingCartLocators();
        };
  }

  public void waitForShoppingCartScreen() {
    WaitHelper.visible(driver, locators.screenTitle(), Duration.ofSeconds(20));
  }

  /** After profile gates, Buy Now may leave you on PDP — open cart or tap Buy Now again. */
  public void ensureShoppingCartAfterBuyNowGates(ProductDetailsPage productDetails, HomePage home) {
    new IdentityVerificationPage(driver, platform).completeIfDisplayed();
    if (WaitHelper.isVisibleWithin(driver, locators.screenTitle(), Duration.ofSeconds(6))) {
      return;
    }
    productDetails.tapBuyNowIfProductDetailsVisible();
    new IdentityVerificationPage(driver, platform).completeIfDisplayed();
    if (WaitHelper.isVisibleWithin(driver, locators.screenTitle(), Duration.ofSeconds(10))) {
      return;
    }
    home.openToolbarShoppingCart();
    waitForShoppingCartScreen();
  }

  public void assertShoppingCartScreenDisplayed() {
    waitForShoppingCartScreen();
    boolean empty = isVisible(locators.emptyCartMessage());
    Assertions.assertTrue(
        empty || WaitHelper.isVisibleWithin(driver, locators.screenTitle(), Duration.ofSeconds(2)),
        "Expected shopping cart title (empty or with line items)");
  }

  public void assertShoppingCartHasLineItems() {
    waitForShoppingCartScreen();
    Assertions.assertFalse(
        isVisible(locators.emptyCartMessage()),
        "Expected at least one cart line item");
  }
}