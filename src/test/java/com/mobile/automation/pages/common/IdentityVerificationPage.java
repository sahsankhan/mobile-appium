package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidIdentityVerificationLocators;
import com.mobile.automation.pages.common.locators.IdentityVerificationLocators;
import com.mobile.automation.pages.ios.locators.IosIdentityVerificationLocators;
import com.mobile.automation.utils.BuyerOtpSupport;
import com.mobile.automation.utils.RegisteredAccountStore;
import com.mobile.automation.utils.ScenarioContext;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * "Verify Your Identity" for new buyers updating recovery contact / phone on Update Info. Existing
 * users with verified identity usually skip this. Dev email OTP is hardcoded 6969 (same as phone).
 */
public class IdentityVerificationPage extends BasePage {

  private static final Logger LOG = LoggerFactory.getLogger(IdentityVerificationPage.class);

  private final Platform platform;
  private final IdentityVerificationLocators locators;

  public IdentityVerificationPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.platform = platform;
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidIdentityVerificationLocators();
          case IOS -> new IosIdentityVerificationLocators();
        };
  }

  public boolean isDisplayed() {
    return WaitHelper.isVisibleWithin(driver, locators.dialogTitle(), Duration.ofSeconds(2));
  }

  /** No-op when the dialog is absent (verified / existing buyer). */
  public void completeIfDisplayed() {
    if (!WaitHelper.isVisibleWithin(driver, locators.dialogTitle(), Duration.ofSeconds(8))) {
      return;
    }
    LOG.info("Verify Your Identity dialog shown — completing email OTP + password for new buyer");
    completeOpenDialog();
    if (WaitHelper.isVisibleWithin(driver, locators.dialogTitle(), Duration.ofSeconds(3))) {
      completeOpenDialog();
    }
    WaitHelper.gone(driver, locators.dialogTitle(), Duration.ofSeconds(35));
  }

  private void completeOpenDialog() {
    requestEmailVerificationCodeIfNeeded();
    enterEmailOtpIfNeeded();
    enterPasswordIfNeeded();
    tapContinue();
  }

  private void requestEmailVerificationCodeIfNeeded() {
    if (!WaitHelper.isVisibleWithin(driver, locators.sendVerificationCodeButton(), Duration.ofSeconds(4))) {
      return;
    }
    tap(locators.sendVerificationCodeButton());
    WaitHelper.isVisibleWithin(driver, locators.otpField(), Duration.ofSeconds(25));
  }

  private void enterEmailOtpIfNeeded() {
    if (!WaitHelper.isVisibleWithin(driver, locators.otpField(), Duration.ofSeconds(15))) {
      return;
    }
    String otp = BuyerOtpSupport.resolveEmailOtpCode();
    WebElement field = WaitHelper.visible(driver, locators.otpField());
    String existing = field.getText() == null ? "" : field.getText().replaceAll("\\D", "");
    if (!existing.equals(otp)) {
      type(locators.otpField(), otp);
    }
    dismissKeyboardIfPresent();
  }

  private void enterPasswordIfNeeded() {
    By password = locators.passwordField();
    if (!WaitHelper.isVisibleWithin(driver, password, Duration.ofSeconds(12))) {
      return;
    }
    type(password, resolveAccountPassword());
    dismissKeyboardIfPresent();
  }

  private void tapContinue() {
    if (WaitHelper.isVisibleWithin(driver, locators.continueButton(), Duration.ofSeconds(5))) {
      tap(locators.continueButton());
      return;
    }
    if (WaitHelper.isVisibleWithin(driver, locators.verifyOrContinueButton(), Duration.ofSeconds(5))) {
      tap(locators.verifyOrContinueButton());
    }
  }

  private static String resolveAccountPassword() {
    ScenarioContext.RegisteredAccount account = ScenarioContext.getLastRegisteredAccountOrNull();
    if (account != null && !account.password().isBlank()) {
      return account.password();
    }
    return RegisteredAccountStore.load()
        .map(ScenarioContext.RegisteredAccount::password)
        .filter(p -> !p.isBlank())
        .orElseThrow(
            () ->
                new IllegalStateException(
                    "Identity verification needs the test account password — sign in with"
                        + " last registered account or set test.user.password"));
  }
}