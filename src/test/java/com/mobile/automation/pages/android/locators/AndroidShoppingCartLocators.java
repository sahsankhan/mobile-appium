package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.ShoppingCartLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class AndroidShoppingCartLocators implements ShoppingCartLocators {

  @Override
  public By screenTitle() {
    return AppiumBy.androidUIAutomator("new UiSelector().text(\"Shopping Cart\")");
  }

  @Override
  public By emptyCartMessage() {
    return AndroidLocatorSupport.resourceId("com.bynfor.dev:id/tvNoCartItem");
  }
}