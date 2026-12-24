package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.CheckoutLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class AndroidCheckoutLocators implements CheckoutLocators {

  @Override
  public By checkoutActionButton() {
    return AppiumBy.androidUIAutomator(
        "new UiSelector().textMatches(\"(?i).*(checkout|proceed to pay|pay now|place order).*\")");
  }

  @Override
  public By totalOrSummaryLabel() {
    return AppiumBy.androidUIAutomator("new UiSelector().textMatches(\"(?i).*(order total|total|subtotal).*\")");
  }

  @Override
  public By taxLineLabel() {
    return AppiumBy.androidUIAutomator("new UiSelector().textMatches(\"(?i).*(tax|avalara).*\")");
  }

  @Override
  public By promoOrCouponField() {
    return AppiumBy.androidUIAutomator(
        "new UiSelector().textMatches(\"(?i).*(coupon|promo|gift card|discount code).*\")");
  }

  @Override
  public By shippingSectionLabel() {
    return AppiumBy.androidUIAutomator("new UiSelector().textMatches(\"(?i).*(shipping|delivery method).*\")");
  }

  @Override
  public By localPickupOption() {
    return AppiumBy.androidUIAutomator("new UiSelector().textMatches(\"(?i).*(local pickup|pick up).*\")");
  }

  @Override
  public By shippingInsuranceOption() {
    return AppiumBy.androidUIAutomator("new UiSelector().textMatches(\"(?i).*(insurance).*\")");
  }
}