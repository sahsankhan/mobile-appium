package com.mobile.automation.pages.common.locators;

import org.openqa.selenium.By;

public interface StripePaymentLocators {

  By payOrPlaceOrderButton();

  By stripeCardNumberField();

  By stripeExpiryField();

  By stripeCvcField();

  By stripePostalCodeField();

  By stripeSheetPayButton();

  By savedPaymentMethodRow();
}