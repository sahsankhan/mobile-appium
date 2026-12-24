package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.BuyerShippingProfileLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class AndroidBuyerShippingProfileLocators implements BuyerShippingProfileLocators {

  private static final String PKG = "com.bynfor.dev";

  @Override
  public By updateInfoTitle() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/tvCreate");
  }

  @Override
  public By closeButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/ib_close");
  }

  @Override
  public By firstNameField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/edt_FirstName");
  }

  @Override
  public By lastNameField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/et_last_name");
  }

  @Override
  public By addressField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/edt_address");
  }

  @Override
  public By cityField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/edt_city");
  }

  @Override
  public By postalCodeField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/et_postal_code");
  }

  @Override
  public By submitUpdateButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/btn_sign_up_complete");
  }
}