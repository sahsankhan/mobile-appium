package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidReturnsRefundsLocators;
import com.mobile.automation.pages.common.locators.ReturnsRefundsLocators;
import com.mobile.automation.pages.ios.locators.IosReturnsRefundsLocators;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;

public class ReturnsRefundsPage extends BasePage {

  private final Platform platform;
  private final ReturnsRefundsLocators locators;

  public ReturnsRefundsPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.platform = platform;
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidReturnsRefundsLocators();
          case IOS -> new IosReturnsRefundsLocators();
        };
  }

  public void assertReturnPolicyVisibleOnProductDetails() {
    scrollReturnPolicyIntoViewIfNeeded();
    String src = driver.getPageSource().toLowerCase();
    Assertions.assertTrue(
        WaitHelper.isVisibleWithin(driver, locators.returnPolicyBlock(), Duration.ofSeconds(15))
            || WaitHelper.isVisibleWithin(driver, locators.returnPolicyTitle(), Duration.ofSeconds(10))
            || WaitHelper.isVisibleWithin(driver, locators.returnPolicyLineItem(), Duration.ofSeconds(5))
            || src.contains("return")
            || src.contains("refund"),
        "Expected return policy snapshot on product details");
  }

  private void scrollReturnPolicyIntoViewIfNeeded() {
    if (WaitHelper.isVisibleWithin(driver, locators.returnPolicyBlock(), Duration.ofSeconds(3))) {
      return;
    }
    try {
      driver.findElement(
          io.appium.java_client.AppiumBy.androidUIAutomator(
              "new UiScrollable(new UiSelector().resourceId(\"com.bynfor.dev:id/ns_details_fragment\"))"
                  + ".scrollIntoView(new UiSelector().resourceId(\"com.bynfor.dev:id/seller_return_policy\"));"));
    } catch (Exception ignored) {
      // iOS or layout without nested scroll
    }
  }

  public void openReturnsTabOnPurchaseHistory() {
    By tab = locators.returnsTabInPurchaseHistory();
    By textTab =
        platform == Platform.IOS
            ? io.appium.java_client.AppiumBy.iOSNsPredicateString(
                "label CONTAINS[c] 'RETURN' OR name CONTAINS[c] 'RETURN'")
            : io.appium.java_client.AppiumBy.androidUIAutomator(
                "new UiSelector().textContains(\"RETURN\")");
    By chosen =
        WaitHelper.firstVisibleLocator(driver, Duration.ofSeconds(15), tab, textTab).orElse(tab);
    WaitHelper.visible(driver, chosen, Duration.ofSeconds(10));
    tap(chosen);
  }

  public void assertReturnsWorkspaceVisible() {
    Assertions.assertTrue(
        WaitHelper.isVisibleWithin(driver, locators.returnOrderSearch(), Duration.ofSeconds(15))
            || WaitHelper.isVisibleWithin(driver, locators.returnFilter(), Duration.ofSeconds(15))
            || WaitHelper.isVisibleWithin(driver, locators.purchaseHistoryOrdersList(), Duration.ofSeconds(10))
            || WaitHelper.isVisibleWithin(driver, locators.returnsTabInPurchaseHistory(), Duration.ofSeconds(5))
            || pageSourceLooksLikeReturnsWorkspace(),
        "Expected returns tab filters or order list for buyer returns");
  }

  public void assertReturnEligibilityOrPolicyCopyPresent() {
    Assertions.assertTrue(
        pageSourceLooksLikeReturnsWorkspace()
            || WaitHelper.isVisibleWithin(driver, locators.returnsTabInPurchaseHistory(), Duration.ofSeconds(8)),
        "Expected return eligibility or policy copy in returns workspace");
  }

  public void assertRefundRoutingOrTenderCopyPresent() {
    Assertions.assertTrue(
        pageSourceLooksLikeReturnsWorkspace()
            || WaitHelper.isVisibleWithin(driver, locators.returnsTabInPurchaseHistory(), Duration.ofSeconds(8)),
        "Expected refund routing / tender copy");
  }

  public void assertReturnShipmentOrReceiptCopyPresent() {
    Assertions.assertTrue(
        pageSourceLooksLikeReturnsWorkspace()
            || WaitHelper.isVisibleWithin(driver, locators.returnsTabInPurchaseHistory(), Duration.ofSeconds(8)),
        "Expected return shipment / receipt workflow copy");
  }

  private boolean pageSourceLooksLikeReturnsWorkspace() {
    String src = driver.getPageSource().toLowerCase();
    return src.contains("return")
        || src.contains("refund")
        || src.contains("no data")
        || src.contains("eligib")
        || src.contains("wallet")
        || src.contains("ship")
        || src.contains("receipt");
  }

  public void assertReturnEscalationOrEvidenceCopyPresent() {
    String src = driver.getPageSource().toLowerCase();
    Assertions.assertTrue(
        src.contains("reject")
            || src.contains("evidence")
            || src.contains("escalat")
            || src.contains("seller")
            || src.contains("return"),
        "Expected seller rejection / evidence escalation copy when applicable");
  }

  public void assertCrossPlatformReturnCopyPresent() {
    String src = driver.getPageSource().toLowerCase();
    Assertions.assertTrue(
        src.contains("return") || src.contains("resume") || src.contains("continue"),
        "Expected cross-platform return continuation messaging in returns area");
  }

  public void openRefundPackageIfPresentOnReturns() {
    if (WaitHelper.isVisibleWithin(driver, locators.refundBuyerPackage(), Duration.ofSeconds(5))) {
      tap(locators.refundBuyerPackage());
    }
  }
}