package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.StripePaymentLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosStripePaymentLocators implements StripePaymentLocators {

  @Override
  public By payOrPlaceOrderButton() {
    return AppiumBy.iOSNsPredicateString("label MATCHES[c] '.*(pay now|place order|confirm payment).*'");
  }

  @Override
  public By stripeCardNumberField() {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeTextField' AND label CONTAINS[c] 'card'");
  }

  @Override
  public By stripeExpiryField() {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeTextField' AND label CONTAINS[c] 'exp'");
  }

  @Override
  public By stripeCvcField() {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeTextField' AND label CONTAINS[c] 'cvc'");
  }

  @Override
  public By stripePostalCodeField() {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeTextField' AND label CONTAINS[c] 'zip'");
  }

  @Override
  public By stripeSheetPayButton() {
    return AppiumBy.iOSNsPredicateString("label MATCHES[c] '.*(pay|confirm).*'");
  }

  @Override
  public By savedPaymentMethodRow() {
    return AppiumBy.iOSNsPredicateString("label MATCHES[c] '.*(visa|mastercard|card).*'");
  }
}