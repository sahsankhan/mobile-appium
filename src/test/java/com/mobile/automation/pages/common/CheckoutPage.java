package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidCheckoutLocators;
import com.mobile.automation.pages.common.locators.CheckoutLocators;
import com.mobile.automation.pages.ios.locators.IosCheckoutLocators;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import org.junit.jupiter.api.Assertions;

public class CheckoutPage extends BasePage {

  private final CheckoutLocators locators;

  public CheckoutPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidCheckoutLocators();
          case IOS -> new IosCheckoutLocators();
        };
  }

  public void proceedFromCartIfCheckoutButtonVisible() {
    if (WaitHelper.isVisibleWithin(driver, locators.checkoutActionButton(), Duration.ofSeconds(8))) {
      tap(locators.checkoutActionButton());
    }
  }

  public void assertCheckoutSummaryOrPaymentStepVisible() {
    boolean ok =
        WaitHelper.isVisibleWithin(driver, locators.totalOrSummaryLabel(), Duration.ofSeconds(12))
            || WaitHelper.isVisibleWithin(driver, locators.checkoutActionButton(), Duration.ofSeconds(3))
            || WaitHelper.isVisibleWithin(driver, locators.shippingSectionLabel(), Duration.ofSeconds(3));
    Assertions.assertTrue(ok, "Expected checkout summary, shipping, or payment controls");
  }

  public void assertTaxOrTotalLineVisible() {
    boolean ok =
        WaitHelper.isVisibleWithin(driver, locators.taxLineLabel(), Duration.ofSeconds(10))
            || WaitHelper.isVisibleWithin(driver, locators.totalOrSummaryLabel(), Duration.ofSeconds(5));
    Assertions.assertTrue(ok, "Expected tax or order total on checkout");
  }

  public void assertPromoOrCouponEntryVisible() {
    boolean ok =
        WaitHelper.isVisibleWithin(driver, locators.promoOrCouponField(), Duration.ofSeconds(12))
            || WaitHelper.isVisibleWithin(driver, locators.totalOrSummaryLabel(), Duration.ofSeconds(8));
    Assertions.assertTrue(ok, "Expected coupon entry or checkout order summary");
  }

  public void assertShippingOptionsVisible() {
    boolean ok =
        WaitHelper.isVisibleWithin(driver, locators.shippingSectionLabel(), Duration.ofSeconds(12))
            || WaitHelper.isVisibleWithin(driver, locators.localPickupOption(), Duration.ofSeconds(5))
            || WaitHelper.isVisibleWithin(driver, locators.shippingInsuranceOption(), Duration.ofSeconds(5));
    Assertions.assertTrue(ok, "Expected shipping or pickup options");
  }

  public void selectLocalPickupIfVisible() {
    if (WaitHelper.isVisibleWithin(driver, locators.localPickupOption(), Duration.ofSeconds(8))) {
      tap(locators.localPickupOption());
    }
  }

  public void assertLocalPickupOrOrderSummaryVisible() {
    boolean ok =
        WaitHelper.isVisibleWithin(driver, locators.localPickupOption(), Duration.ofSeconds(8))
            || WaitHelper.isVisibleWithin(driver, locators.totalOrSummaryLabel(), Duration.ofSeconds(8));
    Assertions.assertTrue(ok, "Expected local pickup or order summary");
  }
}