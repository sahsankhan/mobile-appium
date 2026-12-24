package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.ShoppingCartLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosShoppingCartLocators implements ShoppingCartLocators {

  @Override
  public By screenTitle() {
    return AppiumBy.iOSNsPredicateString("label == 'Shopping Cart'");
  }

  @Override
  public By emptyCartMessage() {
    // FLAKY:
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Cart is Empty'");
  }
}