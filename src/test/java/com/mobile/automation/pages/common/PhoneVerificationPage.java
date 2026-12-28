package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.config.TestConfig;
import com.mobile.automation.pages.android.locators.AndroidPhoneVerificationLocators;
import com.mobile.automation.pages.common.locators.PhoneVerificationLocators;
import com.mobile.automation.pages.ios.locators.IosPhoneVerificationLocators;
import com.mobile.automation.utils.BuyerOtpSupport;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PhoneVerificationPage extends BasePage {

  private static final Logger LOG = LoggerFactory.getLogger(PhoneVerificationPage.class);

  private final Platform platform;
  private final PhoneVerificationLocators locators;

  public PhoneVerificationPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.platform = platform;
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidPhoneVerificationLocators();
          case IOS -> new IosPhoneVerificationLocators();
        };
  }

  /** Sends OTP and submits the dialog when phone field is present on Update Info. */
  public void verifyPhoneOnProfileFormIfRequired() {
    if (!WaitHelper.isVisibleWithin(driver, locators.phoneNumberField(), Duration.ofSeconds(3))) {
      return;
    }
    int maxAttempts = TestConfig.getInt("test.buyer.phone.max.attempts", 12);
    scrollPhoneSectionIntoView();
    for (int attempt = 1; attempt <= maxAttempts; attempt++) {
      String phone = BuyerOtpSupport.configuredPhone();
      LOG.info("Update Info phone attempt {}/{} using {}", attempt, maxAttempts, phone);
      type(locators.phoneNumberField(), phone);
      dismissKeyboardIfPresent();
      if (!tapSendOtpWhenEnabled()) {
        LOG.info("Send OTP control not shown — treating phone as already verified");
        return;
      }
      if (isDuplicatePhoneErrorVisible()) {
        BuyerOtpSupport.rotatePhoneAfterDuplicateError();
        continue;
      }
      if (WaitHelper.isVisibleWithin(driver, locators.otpInputField(), Duration.ofSeconds(8))) {
        completeOtpDialogAfterSend();
        return;
      }
      if (isDuplicatePhoneErrorVisible()) {
        BuyerOtpSupport.rotatePhoneAfterDuplicateError();
        continue;
      }
      if (!tapSendOtpWhenEnabled()) {
        LOG.info("Send OTP control not shown on retry — treating phone as already verified");
        return;
      }
      if (isDuplicatePhoneErrorVisible()) {
        BuyerOtpSupport.rotatePhoneAfterDuplicateError();
        continue;
      }
      if (WaitHelper.isVisibleWithin(driver, locators.otpInputField(), Duration.ofSeconds(20))) {
        completeOtpDialogAfterSend();
        return;
      }
      if (isDuplicatePhoneErrorVisible()) {
        BuyerOtpSupport.rotatePhoneAfterDuplicateError();
      } else {
        throw new IllegalStateException(
            "OTP dialog did not open after Send OTP (attempt "
                + attempt
                + ") — check test.buyer.phone and test.buyer.otp (dev 6969)");
      }
    }
    throw new IllegalStateException(
        "Could not find an unused buyer phone after "
            + maxAttempts
            + " attempts — clear config/buyer-phones.properties or change test.buyer.phone.prefix");
  }

  private boolean isDuplicatePhoneErrorVisible() {
    if (WaitHelper.isVisibleWithin(driver, locators.duplicatePhoneMessage(), Duration.ofSeconds(2))) {
      return true;
    }
    try {
      String src = driver.getPageSource().toLowerCase();
      return src.contains("another account")
          || src.contains("use other phone")
          || src.contains("already on another")
          || src.contains("phone number exist");
    } catch (Exception e) {
      return false;
    }
  }

  private void scrollPhoneSectionIntoView() {
    if (platform != Platform.ANDROID) {
      return;
    }
    try {
      driver.findElement(
          io.appium.java_client.AppiumBy.androidUIAutomator(
              "new UiScrollable(new UiSelector().scrollable(true))"
                  + ".scrollIntoView(new UiSelector().resourceId(\"com.bynfor.dev:id/edt_phone_no\"));"));
    } catch (Exception ignored) {
      // Scroll optional if fields already visible
    }
  }

  /** @return false when the send control is absent (already verified or not on this form). */
  private boolean tapSendOtpWhenEnabled() {
    if (!WaitHelper.isVisibleWithin(driver, locators.sendOtpButton(), Duration.ofSeconds(8))) {
      return false;
    }
    WebElement btn = driver.findElement(locators.sendOtpButton());
    if (!btn.isEnabled()) {
      dismissKeyboardIfPresent();
      if (!WaitHelper.isVisibleWithin(driver, locators.sendOtpButton(), Duration.ofSeconds(3))) {
        return false;
      }
    }
    tap(locators.sendOtpButton());
    return true;
  }

  public void completeOtpDialogIfDisplayed() {
    if (WaitHelper.isVisibleWithin(driver, locators.otpInputField(), Duration.ofSeconds(5))) {
      completeOtpDialogAfterSend();
    }
  }

  private void completeOtpDialogAfterSend() {
    if (!WaitHelper.isVisibleWithin(driver, locators.otpInputField(), Duration.ofSeconds(35))) {
      throw new IllegalStateException(
          "OTP dialog did not open after Send OTP — confirm test.buyer.phone and test.buyer.otp"
              + " (dev hardcoded 6969)");
    }
    String otp = BuyerOtpSupport.resolveOtpCode();
    type(locators.otpInputField(), otp);
    dismissKeyboardIfPresent();
    WaitHelper.visible(driver, locators.verifyOtpButton(), Duration.ofSeconds(15));
    tap(locators.verifyOtpButton());
    WaitHelper.gone(driver, locators.otpInputField(), Duration.ofSeconds(25));
  }
}