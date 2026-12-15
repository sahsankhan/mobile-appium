package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.config.TestConfig;
import com.mobile.automation.pages.android.AndroidRegisterScrollSupport;
import com.mobile.automation.pages.android.locators.AndroidRegisterLocators;
import com.mobile.automation.pages.common.locators.RegisterLocators;
import com.mobile.automation.pages.ios.locators.IosRegisterLocators;
import com.mobile.automation.utils.CaptchaOcrReader;
import com.mobile.automation.utils.RegistrationTestDataFactory;
import com.mobile.automation.utils.ScenarioContext;
import com.mobile.automation.utils.WaitHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebElement;

import java.time.Duration;

public class RegisterPage extends BasePage {

  private static final Logger LOG = LoggerFactory.getLogger(RegisterPage.class);

  private static final String TERMS_CHECKBOX_ID = "com.bynfor.dev:id/checkbox_term_condition";
  private static final String CAPTCHA_IMAGE_ID = "com.bynfor.dev:id/captchaView";
  private static final String CAPTCHA_INPUT_ID = "com.bynfor.dev:id/edtCaptcha";

  private final Platform platform;
  private final RegisterLocators locators;

  public RegisterPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.platform = platform;
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidRegisterLocators();
          case IOS -> new IosRegisterLocators();
        };
  }

  public void waitForCreateAccountScreen() {
    waitVisible(locators.screenTitle());
    waitVisible(locators.preferredUsernameField());
  }

  public void assertIndividualRegistrationFormVisible() {
    waitForCreateAccountScreen();
    waitVisible(locators.emailField());
    waitVisible(locators.passwordField());
    waitVisible(locators.confirmPasswordField());
    waitVisible(locators.registerSubmitButton());
    waitVisible(locators.individualAccountTab());
  }

  public void close() {
    tap(locators.closeButton());
  }

  /** After Register, app may stay on create-account until the user closes it. */
  public void closeIfOnRegisterScreen() {
    if (WaitHelper.isVisibleWithin(driver, locators.screenTitle(), Duration.ofSeconds(3))) {
      close();
      WaitHelper.gone(driver, locators.screenTitle(), Duration.ofSeconds(15));
    }
  }

  public void fillIndividualAccount(ScenarioContext.RegisteredAccount account) {
    waitForCreateAccountScreen();
    type(locators.preferredUsernameField(), account.username());
    type(locators.emailField(), account.email());
    dismissKeyboardIfPresent();
    failIfEmailDomainBlocked();
    type(locators.passwordField(), account.password());
    dismissKeyboardIfPresent();
    scrollToFormSection(CAPTCHA_INPUT_ID, locators.confirmPasswordField());
    type(locators.confirmPasswordField(), account.password());
    dismissKeyboardIfPresent();
  }

  public void acceptTermsAndConditions() {
    scrollToFormSection(TERMS_CHECKBOX_ID, locators.termsAndConditionsCheckbox());
    if (!isCheckboxChecked(locators.termsAndConditionsCheckbox())) {
      WaitHelper.visible(driver, locators.termsAndConditionsCheckbox()).click();
    }
  }

  public void enterCaptchaIfPresent(String captchaText) {
    if (!WaitHelper.isVisibleWithin(driver, locators.captchaInputField(), Duration.ofSeconds(2))) {
      scrollToFormSection(CAPTCHA_INPUT_ID, locators.captchaInputField());
    }
    if (WaitHelper.isVisibleWithin(driver, locators.captchaInputField(), Duration.ofSeconds(5))) {
      type(locators.captchaInputField(), captchaText);
      dismissKeyboardIfPresent();
    }
  }

  public void submitRegistration() {
    scrollToFormSection(TERMS_CHECKBOX_ID, locators.registerSubmitButton());
    tapRegisterWhenEnabled();
  }

  /** @return true when server/UI reports the email is already registered */
  public boolean isEmailAlreadyRegisteredError() {
    waitForSubmitOutcome();
    if (!isStillOnRegisterScreen()) {
      return false;
    }
    String message = readRegistrationFeedbackMessage();
    if (looksLikeDuplicateEmailMessage(message)) {
      LOG.warn("Register rejected duplicate email: {}", message);
      return true;
    }
    return false;
  }

  private boolean isStillOnRegisterScreen() {
    return WaitHelper.isVisibleWithin(driver, locators.emailField(), Duration.ofSeconds(3))
        || WaitHelper.isVisibleWithin(driver, locators.registerSubmitButton(), Duration.ofSeconds(1));
  }

  private void failIfEmailDomainBlocked() {
    waitForEmailFieldValidation();
    String message = readRegistrationFeedbackMessage();
    if (looksLikeBlockedEmailDomainMessage(message)) {
      String domain = RegistrationTestDataFactory.requiredEmailDomain();
      throw new IllegalStateException(
          "Register blocked email domain '"
              + domain
              + "': "
              + message
              + ". Update test.register.email.domain in config.properties to a domain your Bynfor dev/QA environment allows.");
    }
  }

  public boolean isCaptchaRequired() {
    scrollToFormSection(CAPTCHA_INPUT_ID, locators.captchaInputField());
    return WaitHelper.isVisibleWithin(driver, locators.captchaInputField(), Duration.ofSeconds(12));
  }

  /** OCR from {@code captchaView} element screenshot (case-sensitive code on screen). */
  public String readCaptchaCodeFromScreen() {
    scrollToFormSection(CAPTCHA_IMAGE_ID, locators.captchaImageView());
    WebElement captchaImage = WaitHelper.visible(driver, locators.captchaImageView());
    byte[] png = captchaImage.getScreenshotAs(OutputType.BYTES);
    String code = CaptchaOcrReader.readPngBytes(png);
    if (code.isBlank()) {
      throw new IllegalStateException("CAPTCHA OCR returned empty text");
    }
    return code;
  }

  public void refreshCaptchaImage() {
    scrollToFormSection(CAPTCHA_IMAGE_ID, locators.captchaRefreshButton());
    if (isVisible(locators.captchaRefreshButton())) {
      tap(locators.captchaRefreshButton());
      WaitHelper.visible(driver, locators.captchaImageView(), Duration.ofSeconds(10));
    }
  }

  /**
   * OCR + terms + enabled Register, with captcha refresh when OCR length or server validation fails.
   */
  /**
   * @return true if submit ran and UI shows "email already registered" (caller should use a new email)
   */
  public boolean completeCaptchaTermsAndSubmit() {
    String manual = TestConfig.get("test.register.captcha");
    int minLen = TestConfig.getInt("test.register.captcha.minLength", 6);
    int maxLen = TestConfig.getInt("test.register.captcha.maxLength", 8);
    int maxAttempts = TestConfig.getInt("test.register.captcha.maxAttempts", 8);

    for (int attempt = 1; attempt <= maxAttempts; attempt++) {
      if (attempt > 1) {
        refreshCaptchaImage();
      }
      if (isCaptchaRequired()) {
        String code = manual;
        if (code.isBlank()) {
          code = readCaptchaCodeFromScreen();
          if (code.length() < minLen || code.length() > maxLen) {
            continue;
          }
        }
        enterCaptchaIfPresent(code);
        if (!captchaFieldLooksFilled()) {
          LOG.warn("CAPTCHA field empty after type (attempt {}) — retrying OCR", attempt);
          manual = "";
          continue;
        }
      }
      acceptTermsAndConditions();
      if (isRegisterSubmitEnabled()) {
        tapRegisterWhenEnabled();
        return isEmailAlreadyRegisteredError();
      }
      manual = "";
    }
    throw new IllegalStateException(
        "Register did not enable after " + maxAttempts + " CAPTCHA attempt(s) (check OCR or network)");
  }

  public void solveCaptchaFromScreen() {
    // Kept for tests that only fill captcha; full flow uses completeCaptchaTermsAndSubmit.
    if (!isCaptchaRequired()) {
      return;
    }
    String manual = TestConfig.get("test.register.captcha");
    if (!manual.isBlank()) {
      enterCaptchaIfPresent(manual);
      return;
    }
    int minLen = TestConfig.getInt("test.register.captcha.minLength", 6);
    int maxLen = TestConfig.getInt("test.register.captcha.maxLength", 8);
    int maxAttempts = TestConfig.getInt("test.register.captcha.maxAttempts", 8);
    for (int attempt = 1; attempt <= maxAttempts; attempt++) {
      if (attempt > 1) {
        refreshCaptchaImage();
      }
      String code = readCaptchaCodeFromScreen();
      if (code.length() < minLen || code.length() > maxLen) {
        continue;
      }
      enterCaptchaIfPresent(code);
      return;
    }
    throw new IllegalStateException("Could not OCR a valid-length CAPTCHA");
  }

  private void tapRegisterWhenEnabled() {
    for (int tapAttempt = 0; tapAttempt < 3; tapAttempt++) {
      try {
        WaitHelper.enabledAndClickable(driver, locators.registerSubmitButton(), Duration.ofSeconds(45))
            .click();
        acceptSystemDialogsIfShown();
        return;
      } catch (org.openqa.selenium.StaleElementReferenceException stale) {
        LOG.debug("Register button stale on tap — retry {}", tapAttempt + 1);
      }
    }
    WaitHelper.clickable(driver, locators.registerSubmitButton()).click();
    acceptSystemDialogsIfShown();
  }

  private boolean captchaFieldLooksFilled() {
    if (!WaitHelper.isVisibleWithin(driver, locators.captchaInputField(), Duration.ofSeconds(2))) {
      return true;
    }
    try {
      String text = driver.findElement(locators.captchaInputField()).getText();
      return text != null && text.trim().length() >= 4;
    } catch (Exception e) {
      return false;
    }
  }

  private boolean isRegisterSubmitEnabled() {
    try {
      WebElement button = driver.findElement(locators.registerSubmitButton());
      return button.isDisplayed() && button.isEnabled();
    } catch (Exception e) {
      return false;
    }
  }

  private void scrollToFormSection(String androidResourceId, By fallbackLocator) {
    dismissKeyboardIfPresent();
    if (platform == Platform.ANDROID) {
      for (int i = 0; i < 8; i++) {
        if (WaitHelper.isVisibleWithin(driver, fallbackLocator, Duration.ofSeconds(1))) {
          return;
        }
        try {
          AndroidRegisterScrollSupport.scrollIntoView(driver, androidResourceId);
          if (WaitHelper.isVisibleWithin(driver, fallbackLocator, Duration.ofSeconds(2))) {
            return;
          }
        } catch (Exception ignored) {
          AndroidRegisterScrollSupport.scrollDownOnePage(driver);
        }
      }
    } else {
      for (int i = 0; i < 5; i++) {
        if (isVisible(fallbackLocator)) {
          return;
        }
        coarseScrollDown();
      }
    }
    WaitHelper.visible(driver, fallbackLocator);
  }

  private void coarseScrollDown() {
    try {
      driver.executeScript(
          "mobile: scrollGesture",
          java.util.Map.of(
              "left", 100, "top", 400, "width", 500, "height", 900, "direction", "down", "percent", 0.8));
    } catch (Exception ignored) {
      // Optional on some drivers.
    }
  }

  private void waitForSubmitOutcome() {
    WaitHelper.untilTrueOrTimeout(
        driver,
        d -> !isStillOnRegisterScreen() || !readRegistrationFeedbackMessage().isBlank(),
        Duration.ofSeconds(20));
  }

  private void waitForEmailFieldValidation() {
    WaitHelper.untilTrueOrTimeout(
        driver,
        d ->
            !readRegistrationFeedbackMessage().isBlank()
                || WaitHelper.isVisibleWithin(d, locators.passwordField(), Duration.ofSeconds(1)),
        Duration.ofSeconds(12));
  }

  private String readVisibleText(By locator) {
    if (!WaitHelper.isVisibleWithin(driver, locator, Duration.ofSeconds(4))) {
      return "";
    }
    try {
      return driver.findElement(locator).getText();
    } catch (Exception e) {
      return "";
    }
  }

  private String readRegistrationFeedbackMessage() {
    String snackbar = readVisibleText(locators.snackbarMessage());
    if (!snackbar.isBlank()) {
      return snackbar;
    }
    if (!WaitHelper.isVisibleWithin(driver, locators.emailField(), Duration.ofSeconds(2))) {
      return "";
    }
    scrollToFormSection(CAPTCHA_IMAGE_ID, locators.emailField());
    return readVisibleText(locators.emailFieldInlineError());
  }

  private static boolean looksLikeBlockedEmailDomainMessage(String text) {
    if (text == null || text.isBlank()) {
      return false;
    }
    String normalized = text.toLowerCase();
    if (normalized.contains("yopmail") || normalized.contains("mailinator")) {
      return true;
    }
    return (normalized.contains("can't be used")
            || normalized.contains("cannot be used")
            || normalized.contains("not allowed")
            || normalized.contains("disposable")
            || normalized.contains("invalid email")
            || normalized.contains("valid email"))
        && (normalized.contains("register") || normalized.contains("email") || normalized.contains("domain"));
  }

  private static boolean looksLikeDuplicateEmailMessage(String text) {
    if (text == null || text.isBlank()) {
      return false;
    }
    String normalized = text.toLowerCase();
    return normalized.contains("already")
        && (normalized.contains("email")
            || normalized.contains("register")
            || normalized.contains("exist")
            || normalized.contains("taken")
            || normalized.contains("use"));
  }

  private boolean isCheckboxChecked(By checkbox) {
    try {
      String checked = driver.findElement(checkbox).getAttribute("checked");
      return "true".equalsIgnoreCase(checked);
    } catch (Exception e) {
      return false;
    }
  }

  private void acceptSystemDialogsIfShown() {
    for (String label : new String[] {"Allow", "While using the app", "Only this time", "OK"}) {
      try {
        var xpath =
            org.openqa.selenium.By.xpath(
                "//*[contains(@text,'" + label + "') or contains(@label,'" + label + "')]");
        if (driver.findElement(xpath).isDisplayed()) {
          driver.findElement(xpath).click();
        }
      } catch (Exception ignored) {
        // Not shown
      }
    }
  }
}