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
    // Toolbar/logo content-desc — opens the drawer (MCP + Jenkins MOB-RR nav).
    return AppiumBy.accessibilityId("Bynfor");
  }

  @Override
  public By instantBuySectionHeading() {
    return AndroidLocatorSupport.uiAutomator(
        "new UiSelector().textContains(\"INSTANT BUY\")");
  }

  @Override
  public By offerSectionHeading() {
    // Home shows "BEST OFFER" (and sometimes "OFFER") — not an exact "OFFER" label.
    return AndroidLocatorSupport.uiAutomator("new UiSelector().textContains(\"OFFER\")");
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
    // FLAKY: first card in home feed — rvProductBestOfBuy absent on current home layout (MCP Dec 2025)
    return AndroidLocatorSupport.uiAutomator(
        "new UiSelector().resourceId(\""
            + PKG
            + ":id/rvProduct\").childSelector(new UiSelector().className(\"android.widget.FrameLayout\").clickable(true).instance(0))");
  }

  @Override
  public By sealedBidEntry() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/tvSealedBid");
  }

  @Override
  public By instantBuyListingsEntry() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/tvBuyNow");
  }

  @Override
  public By toolbarShoppingCartButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/action_cart");
  }

  @Override
  public By instantBuyPricedProductLabel() {
    return AndroidLocatorSupport.uiAutomator(
        "new UiSelector().resourceId(\""
            + PKG
            + ":id/tvPrice\").textContains(\"$\")");
  }

  @Override
  public By firstInstantBuyProductTile() {
    // FLAKY: first tile under nested rvProduct grid (instant buy section)
    return AndroidLocatorSupport.uiAutomator(
        "new UiSelector().resourceId(\""
            + PKG
            + ":id/rvProduct\").childSelector(new UiSelector().className(\"android.widget.FrameLayout\").clickable(true).instance(0))");
  }

  @Override
  public By bestOfferHomeSection() {
    return AndroidLocatorSupport.uiAutomator("new UiSelector().textContains(\"OFFER\")");
  }

  @Override
  public By bestOfferProductAtIndex(int zeroBasedIndex) {
    return AndroidLocatorSupport.uiAutomator(
        "new UiSelector().resourceId(\""
            + PKG
            + ":id/tvPrice\").textContains(\"$\").instance("
            + zeroBasedIndex
            + ")");
  }
}