package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.CheckoutLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosCheckoutLocators implements CheckoutLocators {

  @Override
  public By checkoutActionButton() {
    return AppiumBy.iOSNsPredicateString("label MATCHES[c] '.*(checkout|pay now|place order).*'");
  }

  @Override
  public By totalOrSummaryLabel() {
    return AppiumBy.iOSNsPredicateString("label MATCHES[c] '.*(total|subtotal).*'");
  }

  @Override
  public By taxLineLabel() {
    return AppiumBy.iOSNsPredicateString("label MATCHES[c] '.*tax.*'");
  }

  @Override
  public By promoOrCouponField() {
    return AppiumBy.iOSNsPredicateString("label MATCHES[c] '.*(coupon|promo|gift).*'");
  }

  @Override
  public By shippingSectionLabel() {
    return AppiumBy.iOSNsPredicateString("label MATCHES[c] '.*shipping.*'");
  }

  @Override
  public By localPickupOption() {
    return AppiumBy.iOSNsPredicateString("label MATCHES[c] '.*pickup.*'");
  }

  @Override
  public By shippingInsuranceOption() {
    return AppiumBy.iOSNsPredicateString("label MATCHES[c] '.*insurance.*'");
  }
}