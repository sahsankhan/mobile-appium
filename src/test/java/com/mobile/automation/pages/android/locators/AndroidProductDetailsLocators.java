package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.ProductDetailsLocators;
import org.openqa.selenium.By;

public class AndroidProductDetailsLocators implements ProductDetailsLocators {

  private static final String PKG = "com.bynfor.dev";

  @Override
  public By productDetailsScroll() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/ns_details_fragment");
  }

  @Override
  public By productName() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/name");
  }

  @Override
  public By buyNowButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/flBuyNow");
  }

  @Override
  public By addToCartButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/flAddToCard");
  }

  @Override
  public By saleEndTimeLabel() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/end_time");
  }

  @Override
  public By makeOfferButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/btnMakeOffer");
  }

  @Override
  public By offerTypeLabel() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/tvOfferType");
  }
}