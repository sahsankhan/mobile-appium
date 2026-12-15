package com.mobile.automation.utils;

import com.mobile.automation.config.TestConfig;

/** Stripe test card defaults (https://docs.stripe.com/testing). */
public final class StripeTestCard {

  private StripeTestCard() {}

  public static String number() {
    return TestConfig.get("test.stripe.card.number", "4242424242424242");
  }

  public static String expiry() {
    return TestConfig.get("test.stripe.card.expiry", "1234");
  }

  public static String cvc() {
    return TestConfig.get("test.stripe.card.cvc", "123");
  }

  public static String postalCode() {
    return TestConfig.get("test.stripe.card.postal", "10001");
  }
}