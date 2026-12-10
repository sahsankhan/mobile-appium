package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.StoreInformationLocators;
import org.openqa.selenium.By;

/** Store Information — appium-mcp Dec 2025, tier 2 resource IDs. */
public class AndroidStoreInformationLocators implements StoreInformationLocators {

  private static final String PKG = "com.bynfor.dev";

  @Override
  public By storeNameField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/et_store_name");
  }

  @Override
  public By aboutStoreField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/et_about_store");
  }

  @Override
  public By storeEmailField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/edt_store_Email");
  }

  @Override
  public By storeLogoLabel() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/tvStoreLogoLabel");
  }

  @Override
  public By updateStorePictureButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/ivUpdateStorePic");
  }
}