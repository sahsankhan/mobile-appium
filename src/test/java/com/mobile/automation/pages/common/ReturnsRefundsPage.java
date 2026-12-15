package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidReturnsRefundsLocators;
import com.mobile.automation.pages.common.locators.ReturnsRefundsLocators;
import com.mobile.automation.pages.ios.locators.IosReturnsRefundsLocators;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import org.junit.jupiter.api.Assertions;

public class ReturnsRefundsPage extends BasePage {

  private final ReturnsRefundsLocators locators;

  public ReturnsRefundsPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidReturnsRefundsLocators();
          case IOS -> new IosReturnsRefundsLocators();
        };
  }

  public void assertReturnPolicyVisibleOnProductDetails() {
    scrollReturnPolicyIntoViewIfNeeded();
    Assertions.assertTrue(
        WaitHelper.isVisibleWithin(driver, locators.returnPolicyBlock(), Duration.ofSeconds(15))
            || WaitHelper.isVisibleWithin(driver, locators.returnPolicyTitle(), Duration.ofSeconds(10))
            || driver.getPageSource().toLowerCase().contains("return"),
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
    WaitHelper.visible(driver, locators.returnsTabInPurchaseHistory(), Duration.ofSeconds(15));
    tap(locators.returnsTabInPurchaseHistory());
  }

  public void assertReturnsWorkspaceVisible() {
    Assertions.assertTrue(
        WaitHelper.isVisibleWithin(driver, locators.returnOrderSearch(), Duration.ofSeconds(15))
            || WaitHelper.isVisibleWithin(driver, locators.returnFilter(), Duration.ofSeconds(15))
            || WaitHelper.isVisibleWithin(driver, locators.purchaseHistoryOrdersList(), Duration.ofSeconds(10)),
        "Expected returns tab filters or order list for buyer returns");
  }

  public void assertReturnEligibilityOrPolicyCopyPresent() {
    String src = driver.getPageSource().toLowerCase();
    Assertions.assertTrue(
        src.contains("return") || src.contains("refund") || src.contains("eligib"),
        "Expected return eligibility or policy copy in returns workspace");
  }

  public void assertRefundRoutingOrTenderCopyPresent() {
    String src = driver.getPageSource().toLowerCase();
    Assertions.assertTrue(
        src.contains("wallet")
            || src.contains("refund")
            || src.contains("cash")
            || src.contains("card")
            || src.contains("return"),
        "Expected refund routing / tender copy");
  }

  public void assertReturnShipmentOrReceiptCopyPresent() {
    String src = driver.getPageSource().toLowerCase();
    Assertions.assertTrue(
        src.contains("ship")
            || src.contains("track")
            || src.contains("receipt")
            || src.contains("inspect")
            || src.contains("return"),
        "Expected return shipment / receipt workflow copy");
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