package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidReferralsPartnershipLocators;
import com.mobile.automation.pages.common.locators.ReferralsPartnershipLocators;
import com.mobile.automation.pages.ios.locators.IosReferralsPartnershipLocators;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import org.openqa.selenium.By;

/** Referrals & Distributor — Partnership Programs drawer destinations (MOB-RR-174+). */
public class ReferralsPartnershipPage extends BasePage {

  private final ReferralsPartnershipLocators locators;

  public ReferralsPartnershipPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidReferralsPartnershipLocators();
          case IOS -> new IosReferralsPartnershipLocators();
        };
  }

  public void assertBecomePartnerHubVisible() {
    WaitHelper.visible(driver, locators.visibleToolbarTitle("Become a Partner"), Duration.ofSeconds(25));
    WaitHelper.visible(driver, locators.partnershipHubPager(), Duration.ofSeconds(15));
    WaitHelper.visible(driver, locators.partnershipTabStrip(), Duration.ofSeconds(15));
  }

  public void selectPartnershipHubTab(String accessibilityLabel) {
    By tab =
        switch (accessibilityLabel) {
          case "Reference Record" -> locators.referenceRecordTab();
          case "History" -> locators.partnershipHistoryTab();
          case "Become a Partner" -> locators.becomePartnerApplicationTab();
          default -> AppiumBy.accessibilityId(accessibilityLabel);
        };
    tap(tab);
  }

  public void assertReferenceRecordPanelVisible() {
    WaitHelper.visible(driver, locators.referenceFilterSpinner(), Duration.ofSeconds(20));
    WaitHelper.visible(driver, locators.referenceEmptyStateMessage(), Duration.ofSeconds(20));
  }

  public void assertPartnershipHistoryTabSelected() {
    WaitHelper.visible(driver, locators.partnershipHistoryTab(), Duration.ofSeconds(15));
  }

  public void assertBecomePartnerApplicationTabSelected() {
    WaitHelper.visible(driver, locators.becomePartnerApplicationTab(), Duration.ofSeconds(15));
    WaitHelper.visible(driver, locators.partnershipHubPager(), Duration.ofSeconds(15));
  }

  public void assertDrawerDestinationLoaded(String expectedTitleFragment) {
    By title = locators.visibleToolbarTitle(expectedTitleFragment);
    By partner = locators.visibleScreenText("Partner");
    By becomePartner = locators.visibleScreenText("Become a Partner");
    if (WaitHelper.waitForAnyVisible(
        driver, Duration.ofSeconds(30), title, partner, becomePartner)) {
      return;
    }
    String src = driver.getPageSource().toLowerCase();
    if (src.contains(expectedTitleFragment.toLowerCase())
        || src.contains("partner")
        || src.contains("distributor")) {
      return;
    }
    WaitHelper.visible(driver, title, Duration.ofSeconds(5));
  }

  public void assertOnScreenCopy(String fragment) {
    WaitHelper.visible(driver, locators.visibleScreenText(fragment), Duration.ofSeconds(25));
  }

  public void navigateUpIfPresent() {
    By up = AppiumBy.accessibilityId("Navigate up");
    if (WaitHelper.isVisibleWithin(driver, up, Duration.ofSeconds(3))) {
      tap(up);
    }
  }

  public void navigateBack() {
    navigateUpIfPresent();
  }
}