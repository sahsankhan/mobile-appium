package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.ProductDetailsLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosProductDetailsLocators implements ProductDetailsLocators {

  @Override
  public By productDetailsScroll() {
    return AppiumBy.iOSNsPredicateString("label == 'Product Details'");
  }

  @Override
  public By productName() {
    // FLAKY: iOS product title id unknown
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeStaticText'");
  }

  @Override
  public By buyNowButton() {
    return AppiumBy.iOSNsPredicateString("label == 'Buy Now'");
  }

  @Override
  public By addToCartButton() {
    return AppiumBy.iOSNsPredicateString("label == 'Add to Cart'");
  }

  @Override
  public By saleEndTimeLabel() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Sale ends'");
  }

  @Override
  public By makeOfferButton() {
    return AppiumBy.iOSNsPredicateString("label == 'Make Offer'");
  }

  @Override
  public By offerTypeLabel() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Offer'");
  }
}