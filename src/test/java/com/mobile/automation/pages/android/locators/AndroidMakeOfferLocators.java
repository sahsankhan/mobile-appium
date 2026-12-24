package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.MakeOfferLocators;
import org.openqa.selenium.By;

public class AndroidMakeOfferLocators implements MakeOfferLocators {

  private static final String PKG = "com.bynfor.dev";

  @Override
  public By offerFormScroll() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/offerScrollView");
  }

  @Override
  public By offerAmountField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/etOfferAmount");
  }

  @Override
  public By offerQuantityField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/etOfferQty");
  }

  @Override
  public By submitOfferButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/ivSubmitOffer");
  }

  @Override
  public By offerCheckoutContainer() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/clMakeOfferCheckOut");
  }

  @Override
  public By snackbarMessage() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/snackbar_text");
  }

  @Override
  public By rejectionStatusOnScreen() {
    return AndroidLocatorSupport.uiAutomator(
        "new UiSelector().resourceId(\""
            + PKG
            + ":id/tvStatus\").textMatches(\"(?i).*(reject|not accepted|below|reserve|minimum).*\")");
  }
}