package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.ManageOffersLocators;
import org.openqa.selenium.By;

public class AndroidManageOffersLocators implements ManageOffersLocators {

  private static final String PKG = "com.bynfor.dev";

  @Override
  public By manageOffersList() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/rvOffers");
  }

  @Override
  public By manageOffersTabLayout() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/tabLayout");
  }

  @Override
  public By offerStatusLabel() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/tvStatus");
  }

  @Override
  public By payNowButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/btnPay");
  }

  @Override
  public By offerCheckoutContainer() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/clMakeOfferCheckOut");
  }

  @Override
  public By historyTab(String label) {
    return AndroidLocatorSupport.uiAutomator(
        "new UiSelector().className(\"android.widget.TextView\").text(\""
            + label.replace("\\", "\\\\").replace("\"", "\\\"")
            + "\")");
  }
}