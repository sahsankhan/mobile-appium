package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.StripePaymentLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class AndroidStripePaymentLocators implements StripePaymentLocators {

  @Override
  public By payOrPlaceOrderButton() {
    return AppiumBy.androidUIAutomator(
        "new UiSelector().textMatches(\"(?i).*(pay now|place order|confirm|complete payment|submit order).*\")");
  }

  @Override
  public By stripeCardNumberField() {
    return AppiumBy.androidUIAutomator(
        "new UiSelector().resourceIdMatches(\"(?i).*(card_number|cardmultiline).*\")"
            + ".className(\"android.widget.EditText\")");
  }

  @Override
  public By stripeExpiryField() {
    return AppiumBy.androidUIAutomator(
        "new UiSelector().resourceIdMatches(\"(?i).*(exp.*date|expiration).*\")"
            + ".className(\"android.widget.EditText\")");
  }

  @Override
  public By stripeCvcField() {
    return AppiumBy.androidUIAutomator(
        "new UiSelector().resourceIdMatches(\"(?i).*(cvc|cvv).*\").className(\"android.widget.EditText\")");
  }

  @Override
  public By stripePostalCodeField() {
    return AppiumBy.androidUIAutomator(
        "new UiSelector().resourceIdMatches(\"(?i).*(postal|zip).*\")"
            + ".className(\"android.widget.EditText\")");
  }

  @Override
  public By stripeSheetPayButton() {
    return AppiumBy.androidUIAutomator(
        "new UiSelector().resourceIdMatches(\"(?i).*(primary_button|confirm_button).*\")");
  }

  @Override
  public By savedPaymentMethodRow() {
    return AppiumBy.androidUIAutomator(
        "new UiSelector().textMatches(\"(?i).*(visa|mastercard|card ending|••••).*\")");
  }
}