package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.MakeOfferLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosMakeOfferLocators implements MakeOfferLocators {

  @Override
  public By offerFormScroll() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Make Offer'");
  }

  @Override
  public By offerAmountField() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Offer amount'");
  }

  @Override
  public By offerQuantityField() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Qty'");
  }

  @Override
  public By submitOfferButton() {
    return AppiumBy.iOSNsPredicateString("label == 'Submit'");
  }

  @Override
  public By offerCheckoutContainer() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Checkout'");
  }

  @Override
  public By snackbarMessage() {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeStaticText'");
  }

  @Override
  public By rejectionStatusOnScreen() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Reject'");
  }
}