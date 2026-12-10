package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.HomeLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

/** Signed-in home / dashboard — appium-mcp Dec 2025. */
public class AndroidHomeLocators implements HomeLocators {

  private static final String PKG = "com.bynfor.dev";

  @Override
  public By productSearchField() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/edt_product_search");
  }

  @Override
  public By hamburgerMenuButton() {
    return AppiumBy.accessibilityId("Bynfor");
  }

  @Override
  public By bottomNavHome() {
    return AndroidLocatorSupport.accessibilityOrResourceId("Home", PKG + ":id/dashboard_home");
  }

  @Override
  public By bottomNavAccount() {
    return AndroidLocatorSupport.accessibilityOrResourceId("Account", PKG + ":id/dashboard_Account");
  }

  @Override
  public By bottomNavMoments() {
    return AndroidLocatorSupport.accessibilityOrResourceId("Moments", PKG + ":id/dashboard_Moments");
  }

  @Override
  public By bottomNavLiveChat() {
    return AndroidLocatorSupport.accessibilityOrResourceId("Live Chat", PKG + ":id/dashboard_message");
  }

  @Override
  public By bottomNavSelectedLabel(String label) {
    return AndroidLocatorSupport.uiAutomator(
        "new UiSelector().resourceId(\""
            + PKG
            + ":id/navigation_bar_item_large_label_view\").text(\""
            + escape(label)
            + "\")");
  }

  @Override
  public By siteTabByLabel(String label) {
  return AppiumBy.androidUIAutomator(
        "new UiSelector().resourceId(\""
            + PKG
            + ":id/tvName\").text(\""
            + escape(label)
            + "\")");
  }

  private static String escape(String value) {
    return value.replace("\\", "\\\\").replace("\"", "\\\"");
  }

  @Override
  public By firstFeaturedProductCard() {
    // FLAKY: first card in home feed — no stable product id on tile container
    return AndroidLocatorSupport.uiAutomator(
        "new UiSelector().resourceId(\""
            + PKG
            + ":id/rvProductBestOfBuy\").childSelector(new UiSelector().className(\"android.widget.FrameLayout\").clickable(true).instance(0))");
  }
}