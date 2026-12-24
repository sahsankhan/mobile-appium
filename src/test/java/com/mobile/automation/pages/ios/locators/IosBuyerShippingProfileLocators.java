package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.BuyerShippingProfileLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosBuyerShippingProfileLocators implements BuyerShippingProfileLocators {

  @Override
  public By updateInfoTitle() {
    return AppiumBy.iOSNsPredicateString("label == 'Update Info'");
  }

  @Override
  public By closeButton() {
    return AppiumBy.iOSNsPredicateString("label == 'Cancel'");
  }

  @Override
  public By firstNameField() {
    return AppiumBy.iOSNsPredicateString("label == 'First Name'");
  }

  @Override
  public By lastNameField() {
    return AppiumBy.iOSNsPredicateString("label == 'Last Name'");
  }

  @Override
  public By addressField() {
    return AppiumBy.iOSNsPredicateString("label == 'Address'");
  }

  @Override
  public By cityField() {
    return AppiumBy.iOSNsPredicateString("label == 'City'");
  }

  @Override
  public By postalCodeField() {
    return AppiumBy.iOSNsPredicateString("label == 'Postal Code'");
  }

  @Override
  public By submitUpdateButton() {
    return AppiumBy.iOSNsPredicateString("label == 'Update Info'");
  }
}