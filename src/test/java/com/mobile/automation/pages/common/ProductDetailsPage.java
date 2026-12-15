package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidProductDetailsLocators;
import com.mobile.automation.pages.common.locators.ProductDetailsLocators;
import com.mobile.automation.pages.ios.locators.IosProductDetailsLocators;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;

public class ProductDetailsPage extends BasePage {

  private final ProductDetailsLocators locators;

  public ProductDetailsPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidProductDetailsLocators();
          case IOS -> new IosProductDetailsLocators();
        };
  }

  public void waitForProductDetailsScreen() {
    WaitHelper.visible(driver, locators.productDetailsScroll(), Duration.ofSeconds(20));
    WaitHelper.visible(driver, locators.buyNowButton());
    WaitHelper.visible(driver, locators.addToCartButton());
  }

  public void assertBuyNowAndAddToCartVisible() {
    waitForProductDetailsScreen();
    Assertions.assertTrue(isVisible(locators.productName()), "Expected product title on PDP");
  }

  public void tapBuyNow() {
    waitForProductDetailsScreen();
    tap(locators.buyNowButton());
  }

  public void tapBuyNowIfProductDetailsVisible() {
    if (WaitHelper.isVisibleWithin(driver, locators.buyNowButton(), Duration.ofSeconds(5))) {
      tap(locators.buyNowButton());
    }
  }

  public void tapAddToCart() {
    waitForProductDetailsScreen();
    tap(locators.addToCartButton());
  }

  public void tapBuyNowTwiceInQuickSuccession() {
    waitForProductDetailsScreen();
    tap(locators.buyNowButton());
    tap(locators.buyNowButton());
  }

  public void assertSaleDeadlineLabelVisible() {
    waitForProductDetailsScreen();
    org.junit.jupiter.api.Assertions.assertTrue(
        WaitHelper.isVisibleWithin(driver, locators.saleEndTimeLabel(), Duration.ofSeconds(10)),
        "Expected sale end / auction deadline on product details");
  }

  public void scrollToMakeOfferAndTap() {
    scrollMakeOfferIntoViewIfNeeded();
    WaitHelper.visible(driver, locators.makeOfferButton(), Duration.ofSeconds(15));
    tap(locators.makeOfferButton());
  }

  public boolean offerTypeTextContains(String keyword) {
    if (!WaitHelper.isVisibleWithin(driver, locators.productName(), Duration.ofSeconds(8))
        && !WaitHelper.isVisibleWithin(driver, locators.makeOfferButton(), Duration.ofSeconds(5))) {
      return false;
    }
    if (WaitHelper.isVisibleWithin(driver, locators.offerTypeLabel(), Duration.ofSeconds(3))) {
      String text = driver.findElement(locators.offerTypeLabel()).getText();
      return text != null && text.toLowerCase().contains(keyword.toLowerCase());
    }
    // FLAKY: fallback to screen copy when tvOfferType is absent on simplified PDP
    String dump = driver.getPageSource().toLowerCase();
    return dump.contains(keyword.toLowerCase());
  }

  public void navigateBackToHomeIfPossible() {
    By up = AppiumBy.accessibilityId("Navigate up");
    if (WaitHelper.isVisibleWithin(driver, up, Duration.ofSeconds(3))) {
      tap(up);
      return;
    }
    driver.navigate().back();
  }

  private void scrollMakeOfferIntoViewIfNeeded() {
    if (!WaitHelper.isVisibleWithin(driver, locators.makeOfferButton(), Duration.ofSeconds(2))) {
      try {
        driver.findElement(
            AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().resourceId(\"com.bynfor.dev:id/ns_details_fragment\"))"
                    + ".scrollIntoView(new UiSelector().resourceId(\"com.bynfor.dev:id/btnMakeOffer\"));"));
      } catch (Exception ignored) {
        // iOS or layout without scroll container
      }
    }
  }
}