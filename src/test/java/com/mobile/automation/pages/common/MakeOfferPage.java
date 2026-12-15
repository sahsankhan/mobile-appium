package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.config.TestConfig;
import com.mobile.automation.pages.android.locators.AndroidMakeOfferLocators;
import com.mobile.automation.pages.common.locators.MakeOfferLocators;
import com.mobile.automation.pages.ios.locators.IosMakeOfferLocators;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;

public class MakeOfferPage extends BasePage {

  private final MakeOfferLocators locators;

  public MakeOfferPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidMakeOfferLocators();
          case IOS -> new IosMakeOfferLocators();
        };
  }

  public void waitForMakeOfferForm() {
    WaitHelper.visible(driver, locators.offerAmountField(), Duration.ofSeconds(20));
    WaitHelper.visible(driver, locators.submitOfferButton());
  }

  public void submitOfferAmountAndQuantity(String amount, String quantity) {
    waitForMakeOfferForm();
    type(locators.offerAmountField(), amount);
    if (WaitHelper.isVisibleWithin(driver, locators.offerQuantityField(), Duration.ofSeconds(2))) {
      type(locators.offerQuantityField(), quantity);
    }
    dismissKeyboardIfPresent();
    tap(locators.submitOfferButton());
  }

  public void submitBelowThresholdOfferFromConfig() {
    String amount = TestConfig.get("test.offer.below.threshold.amount", "1");
    String qty = TestConfig.get("test.offer.quantity", "1");
    submitOfferAmountAndQuantity(amount, qty);
  }

  public void assertOfferRejectedWithoutPayableCheckout() {
    Assertions.assertTrue(
        waitForRejectionFeedback(Duration.ofSeconds(25)),
        "Expected offer rejection feedback (dialog, snackbar, or status label)");
    Assertions.assertFalse(
        WaitHelper.isVisibleWithin(driver, locators.offerCheckoutContainer(), Duration.ofSeconds(3)),
        "Offer checkout container should not appear for a rejected below-threshold offer");
  }

  public void assertStripePaymentSheetNotShown() {
    By stripeCard = By.id("com.bynfor.dev:id/card_number_field");
    Assertions.assertFalse(
        WaitHelper.isVisibleWithin(driver, stripeCard, Duration.ofSeconds(5)),
        "Stripe payment UI should not be reachable after offer rejection");
  }

  private boolean waitForRejectionFeedback(Duration timeout) {
    long deadline = System.currentTimeMillis() + timeout.toMillis();
    while (System.currentTimeMillis() < deadline) {
      if (WaitHelper.isVisibleWithin(driver, locators.snackbarMessage(), Duration.ofSeconds(1))) {
        String text = driver.findElement(locators.snackbarMessage()).getText();
        if (text != null && containsRejectionCopy(text)) {
          return true;
        }
      }
      if (WaitHelper.isVisibleWithin(driver, locators.rejectionStatusOnScreen(), Duration.ofSeconds(1))) {
        return true;
      }
      By alert = By.id("android:id/message");
      if (WaitHelper.isVisibleWithin(driver, alert, Duration.ofSeconds(1))) {
        String text = driver.findElement(alert).getText();
        if (text != null && containsRejectionCopy(text)) {
          dismissAndroidAlertIfPresent();
          return true;
        }
      }
      if (containsRejectionCopy(driver.getPageSource())) {
        return true;
      }
      try {
        Thread.sleep(400);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        return false;
      }
    }
    return false;
  }

  private static boolean containsRejectionCopy(String text) {
    if (text == null || text.isBlank()) {
      return false;
    }
    String lower = text.toLowerCase();
    return lower.contains("reject")
        || lower.contains("not accepted")
        || lower.contains("reserve")
        || lower.contains("minimum")
        || lower.contains("below");
  }

  private void dismissAndroidAlertIfPresent() {
    By ok = By.id("android:id/button1");
    if (isVisible(ok)) {
      tap(ok);
    }
  }
}