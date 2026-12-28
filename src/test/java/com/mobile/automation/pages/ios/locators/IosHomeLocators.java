package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.HomeLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosHomeLocators implements HomeLocators {

  @Override
  public By productSearchField() {
    // Do not match SpringBoard Spotlight ("Search") — only the in-app marketplace field.
    return AppiumBy.iOSNsPredicateString(
        "placeholderValue CONTAINS[c] 'Search Any' OR value CONTAINS[c] 'Search Any'");
  }

  @Override
  public By hamburgerMenuButton() {
    // Left nav (user drawer). `ic menu` is the search-bar category list, not logout.
    return AppiumBy.accessibilityId("Menu");
  }

  @Override
  public By bottomNavHome() {
    return AppiumBy.iOSNsPredicateString("label == 'Home' OR name == 'Home'");
  }

  @Override
  public By bottomNavAccount() {
    return AppiumBy.iOSNsPredicateString("label == 'Account' OR name == 'Account'");
  }

  @Override
  public By bottomNavMoments() {
    return AppiumBy.iOSNsPredicateString("label == 'Moments' OR name == 'Moments'");
  }

  @Override
  public By bottomNavLiveChat() {
    return AppiumBy.iOSNsPredicateString("label == 'Live Chat' OR name == 'Live Chat'");
  }

  @Override
  public By bottomNavSelectedLabel(String label) {
    String escaped = label.replace("'", "\\'");
    return AppiumBy.iOSNsPredicateString(
        "label == '" + escaped + "' OR name == '" + escaped + "'");
  }

  @Override
  public By siteTabByLabel(String label) {
    return AppiumBy.iOSNsPredicateString("label == '" + label.replace("'", "\\'") + "'");
  }

  @Override
  public By firstFeaturedProductCard() {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeCell'");
  }

  @Override
  public By sealedBidEntry() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'SEALED BID'");
  }

  @Override
  public By instantBuyListingsEntry() {
    // FLAKY: iOS label unknown until device exploration
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'INSTANT BUY'");
  }

  @Override
  public By instantBuySectionHeading() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'INSTANT BUY'");
  }

  @Override
  public By offerSectionHeading() {
    return AppiumBy.iOSNsPredicateString("label == 'OFFER' OR label CONTAINS[c] 'Offer'");
  }

  @Override
  public By instantBuyPricedProductLabel() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS '$'");
  }

  @Override
  public By firstInstantBuyProductTile() {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeCell'");
  }

  @Override
  public By toolbarShoppingCartButton() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Cart'");
  }

  @Override
  public By bestOfferHomeSection() {
    return AppiumBy.iOSNsPredicateString("label == 'OFFER' OR label CONTAINS[c] 'Offer'");
  }

  @Override
  public By bestOfferProductAtIndex(int zeroBasedIndex) {
    return AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeCell'");
  }
}