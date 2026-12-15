package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;

public class OrderConfirmationPage extends BasePage {

  private final Platform platform;

  public OrderConfirmationPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.platform = platform;
  }

  public void assertPaymentConfirmationOrReceiptVisible() {
    boolean ok =
        WaitHelper.isVisibleWithin(driver, confirmationLabel(), Duration.ofSeconds(45))
            || WaitHelper.isVisibleWithin(driver, receiptOrInvoiceLabel(), Duration.ofSeconds(8));
    Assertions.assertTrue(
        ok, "Expected payment success, receipt, or order confirmation after Stripe checkout");
    dismissRateSellerIfPresent();
  }

  public void dismissRateSellerIfPresent() {
    By later =
        platform == Platform.ANDROID
            ? AppiumBy.androidUIAutomator(
                "new UiSelector().textMatches(\"(?i).*(later|skip|not now|close).*\")")
            : AppiumBy.iOSNsPredicateString("label MATCHES[c] '.*(later|skip|not now|close).*'");
    if (WaitHelper.isVisibleWithin(driver, later, Duration.ofSeconds(6))) {
      tap(later);
    }
    By rateClose =
        platform == Platform.ANDROID
            ? AppiumBy.androidUIAutomator(
                "new UiSelector().textMatches(\"(?i).*(rate|rating).*\")")
            : AppiumBy.iOSNsPredicateString("label CONTAINS[c] 'rate'");
    if (WaitHelper.isVisibleWithin(driver, rateClose, Duration.ofSeconds(3))) {
      By closeX =
          platform == Platform.ANDROID
              ? AppiumBy.androidUIAutomator("new UiSelector().description(\"Cancel\")")
              : AppiumBy.accessibilityId("Close");
      if (isVisible(closeX)) {
        tap(closeX);
      }
    }
  }

  private By confirmationLabel() {
    if (platform == Platform.ANDROID) {
      return AppiumBy.androidUIAutomator(
          "new UiSelector().textMatches("
              + "\"(?i).*(thank you|order confirmed|payment successful|purchase complete|receipt).*\")");
    }
    return AppiumBy.iOSNsPredicateString(
        "label MATCHES[c] '.*(thank you|order confirmed|payment successful|receipt).*'");
  }

  private By receiptOrInvoiceLabel() {
    if (platform == Platform.ANDROID) {
      return AppiumBy.androidUIAutomator(
          "new UiSelector().textMatches(\"(?i).*(invoice|order #|order id|view receipt).*\")");
    }
    return AppiumBy.iOSNsPredicateString("label MATCHES[c] '.*(invoice|receipt|order).*'");
  }
}