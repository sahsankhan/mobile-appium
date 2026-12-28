package com.mobile.automation.pages.ios.locators;

import com.mobile.automation.pages.common.locators.ReferralsPartnershipLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IosReferralsPartnershipLocators implements ReferralsPartnershipLocators {

  @Override
  public By partnershipHubPager() {
    return AppiumBy.iOSNsPredicateString("name == 'viewBecomePartner'");
  }

  @Override
  public By partnershipTabStrip() {
    return AppiumBy.iOSNsPredicateString("name == 'tblBecomePartner'");
  }

  @Override
  public By referenceRecordTab() {
    return AppiumBy.iOSNsPredicateString("label == 'Reference Record'");
  }

  @Override
  public By partnershipHistoryTab() {
    return AppiumBy.iOSNsPredicateString("label == 'History'");
  }

  @Override
  public By becomePartnerApplicationTab() {
    return AppiumBy.iOSNsPredicateString("label == 'Become a Partner'");
  }

  @Override
  public By referenceFilterSpinner() {
    return AppiumBy.iOSNsPredicateString("name == 'spReferenceFilter'");
  }

  @Override
  public By referenceEmptyStateMessage() {
    return AppiumBy.iOSNsPredicateString("label CONTAINS 'reference'");
  }

  @Override
  public By visibleToolbarTitle(String title) {
    // FLAKY: title not confirmed on iOS — needs accessibility id from devs
    String escaped = title.replace("'", "\\'");
    return AppiumBy.iOSNsPredicateString("label CONTAINS[c] '" + escaped + "'");
  }

  @Override
  public By visibleScreenText(String text) {
    return AppiumBy.iOSNsPredicateString(
        "label CONTAINS '" + text.replace("'", "\\'") + "'");
  }
}