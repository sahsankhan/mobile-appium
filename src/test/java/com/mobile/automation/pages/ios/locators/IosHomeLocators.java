package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.HomeLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosHomeLocators implements HomeLocators {

  @Override
  public By productSearchField() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'Search'");
  }

  @Override
  public By hamburgerMenuButton() {
    return AppiumBy.iOSNsPredicateString("label == 'Bynfor'");
  }

  @Override
  public By bottomNavHome() {
    return AppiumBy.iOSNsPredicateString("label == 'Home'");
  }

  @Override
  public By bottomNavAccount() {
    return AppiumBy.iOSNsPredicateString("label == 'Account'");
  }

  @Override
  public By bottomNavMoments() {
    return AppiumBy.iOSNsPredicateString("label == 'Moments'");
  }

  @Override
  public By bottomNavLiveChat() {
    return AppiumBy.iOSNsPredicateString("label == 'Live Chat'");
  }

  @Override
  public By bottomNavSelectedLabel(String label) {
    return AppiumBy.iOSNsPredicateString("label == '" + label.replace("'", "\\'") + "'");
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