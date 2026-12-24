package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidStripePaymentLocators;
import com.mobile.automation.pages.common.locators.StripePaymentLocators;
import com.mobile.automation.pages.ios.locators.IosStripePaymentLocators;
import com.mobile.automation.utils.StripeTestCard;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.remote.SupportsContextSwitching;
import java.time.Duration;
import java.util.Set;
import org.openqa.selenium.By;

public class StripePaymentPage extends BasePage {

  private final Platform platform;
  private final StripePaymentLocators locators;

  public StripePaymentPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.platform = platform;
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidStripePaymentLocators();
          case IOS -> new IosStripePaymentLocators();
        };
  }

  /** Advances checkout wizard and pays with Stripe test card (native sheet or WebView). */
  public void completePaymentWithStripeTestCard() {
    advanceCheckoutUntilPaymentStep();
    enterStripeTestCardIfNeeded();
    confirmPayment();
  }

  public void attemptDuplicatePaymentSubmit() {
    if (WaitHelper.isVisibleWithin(driver, locators.payOrPlaceOrderButton(), Duration.ofSeconds(5))) {
      tap(locators.payOrPlaceOrderButton());
    }
    if (WaitHelper.isVisibleWithin(driver, locators.stripeSheetPayButton(), Duration.ofSeconds(3))) {
      tap(locators.stripeSheetPayButton());
    }
  }

  private void advanceCheckoutUntilPaymentStep() {
    for (int i = 0; i < 6; i++) {
      if (paymentInputsOrSavedCardVisible()) {
        return;
      }
      if (WaitHelper.isVisibleWithin(driver, locators.payOrPlaceOrderButton(), Duration.ofSeconds(4))) {
        tap(locators.payOrPlaceOrderButton());
        continue;
      }
      By checkoutContinue = checkoutContinueButton();
      if (WaitHelper.isVisibleWithin(driver, checkoutContinue, Duration.ofSeconds(3))) {
        tap(checkoutContinue);
      } else {
        break;
      }
    }
  }

  private By checkoutContinueButton() {
    if (platform == Platform.ANDROID) {
      return io.appium.java_client.AppiumBy.androidUIAutomator(
          "new UiSelector().textMatches(\"(?i).*(continue|next|proceed to pay|checkout).*\")");
    }
    return io.appium.java_client.AppiumBy.iOSNsPredicateString(
        "label MATCHES[c] '.*(continue|next|checkout|pay).*'");
  }

  private boolean paymentInputsOrSavedCardVisible() {
    return WaitHelper.isVisibleWithin(driver, locators.stripeCardNumberField(), Duration.ofSeconds(2))
        || WaitHelper.isVisibleWithin(driver, locators.savedPaymentMethodRow(), Duration.ofSeconds(2))
        || WaitHelper.isVisibleWithin(driver, locators.stripeSheetPayButton(), Duration.ofSeconds(2));
  }

  private void enterStripeTestCardIfNeeded() {
    if (WaitHelper.isVisibleWithin(driver, locators.savedPaymentMethodRow(), Duration.ofSeconds(4))) {
      return;
    }
    if (WaitHelper.isVisibleWithin(driver, locators.stripeCardNumberField(), Duration.ofSeconds(5))) {
      type(locators.stripeCardNumberField(), StripeTestCard.number());
      if (isVisible(locators.stripeExpiryField())) {
        type(locators.stripeExpiryField(), StripeTestCard.expiry());
      }
      if (isVisible(locators.stripeCvcField())) {
        type(locators.stripeCvcField(), StripeTestCard.cvc());
      }
      if (isVisible(locators.stripePostalCodeField())) {
        type(locators.stripePostalCodeField(), StripeTestCard.postalCode());
      }
      dismissKeyboardIfPresent();
      return;
    }
    tryStripeWebViewCardEntry();
  }

  private void tryStripeWebViewCardEntry() {
    if (platform != Platform.ANDROID || !(driver instanceof SupportsContextSwitching contextDriver)) {
      return;
    }
    Set<String> contexts = contextDriver.getContextHandles();
    for (String ctx : contexts) {
      if (!ctx.toLowerCase().contains("webview")) {
        continue;
      }
      contextDriver.context(ctx);
      By card =
          io.appium.java_client.AppiumBy.xpath(
              "//input[contains(@name,'cardnumber') or contains(@autocomplete,'cc-number')]");
      if (WaitHelper.isVisibleWithin(driver, card, Duration.ofSeconds(6))) {
        type(card, StripeTestCard.number());
        By exp =
            io.appium.java_client.AppiumBy.xpath(
                "//input[contains(@name,'exp-date') or contains(@autocomplete,'cc-exp')]");
        if (isVisible(exp)) {
          type(exp, StripeTestCard.expiry());
        }
        By cvc =
            io.appium.java_client.AppiumBy.xpath(
                "//input[contains(@name,'cvc') or contains(@autocomplete,'cc-csc')]");
        if (isVisible(cvc)) {
          type(cvc, StripeTestCard.cvc());
        }
        By zip =
            io.appium.java_client.AppiumBy.xpath(
                "//input[contains(@name,'postal') or contains(@autocomplete,'postal-code')]");
        if (isVisible(zip)) {
          type(zip, StripeTestCard.postalCode());
        }
      }
      contextDriver.context("NATIVE_APP");
      return;
    }
  }

  private void confirmPayment() {
    if (WaitHelper.isVisibleWithin(driver, locators.stripeSheetPayButton(), Duration.ofSeconds(8))) {
      tap(locators.stripeSheetPayButton());
    } else if (WaitHelper.isVisibleWithin(
        driver, locators.payOrPlaceOrderButton(), Duration.ofSeconds(5))) {
      tap(locators.payOrPlaceOrderButton());
    }
  }
}