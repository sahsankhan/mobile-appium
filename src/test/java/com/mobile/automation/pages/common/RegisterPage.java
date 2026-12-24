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
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebElement;

import java.time.Duration;

public class RegisterPage extends BasePage {

  private static final Logger LOG = LoggerFactory.getLogger(RegisterPage.class);

  private static final String TERMS_CHECKBOX_ID = "com.bynfor.dev:id/checkbox_term_condition";
  private static final String CAPTCHA_IMAGE_ID = "com.bynfor.dev:id/captchaView";
  private static final String CAPTCHA_INPUT_ID = "com.bynfor.dev:id/edtCaptcha";

  private static final By IOS_TERMS_TITLE = AppiumBy.accessibilityId("Term and Conditions");
  private static final By IOS_TERMS_ACCEPT =
      AppiumBy.iOSNsPredicateString("name == 'Accept' AND type == 'XCUIElementTypeButton'");
  private static final By IOS_TERMS_DOWN_ARROW = AppiumBy.accessibilityId("down arrow");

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
    typePasswordField(locators.passwordField(), account.password());
    if (platform != Platform.IOS || !isUnobstructedOnIos(locators.confirmPasswordField())) {
      scrollToFormSection(CAPTCHA_INPUT_ID, locators.confirmPasswordField());
    }
    typePasswordField(locators.confirmPasswordField(), account.password());
  }

  public void acceptTermsAndConditions() {
    if (isRegisterSubmitEnabled()) {
      return;
    }
    if (platform == Platform.IOS && isIosTermsDocumentVisible()) {
      acceptIosTermsDocument();
      return;
    }
    scrollToFormSection(TERMS_CHECKBOX_ID, locators.termsAndConditionsCheckbox());
    if (isRegisterSubmitEnabled() || isCheckboxChecked(locators.termsAndConditionsCheckbox())) {
      return;
    }
    WebElement terms;
    try {
      terms = WaitHelper.visible(driver, locators.termsAndConditionsCheckbox(), Duration.ofSeconds(5));
    } catch (org.openqa.selenium.TimeoutException e) {
      terms = WaitHelper.present(driver, locators.termsAndConditionsCheckbox());
    }
    terms.click();
    if (platform == Platform.IOS) {
      WaitHelper.untilTrueOrTimeout(
          driver, d -> isIosTermsDocumentVisible() || isRegisterSubmitEnabled(), Duration.ofSeconds(5));
      if (isIosTermsDocumentVisible()) {
        acceptIosTermsDocument();
      }
    }
  }

  public void enterCaptchaIfPresent(String captchaText) {
    if (!WaitHelper.isVisibleWithin(driver, locators.captchaInputField(), Duration.ofSeconds(2))
        || (platform == Platform.IOS && !isUnobstructedOnIos(locators.captchaInputField()))) {
      scrollToFormSection(CAPTCHA_INPUT_ID, locators.captchaInputField());
    }
    if (WaitHelper.isVisibleWithin(driver, locators.captchaInputField(), Duration.ofSeconds(5))
        || isPresent(locators.captchaInputField())) {
      if (platform == Platform.IOS) {
        WebElement field;
        try {
          field = WaitHelper.visible(driver, locators.captchaInputField(), Duration.ofSeconds(5));
        } catch (org.openqa.selenium.TimeoutException e) {
          field = WaitHelper.present(driver, locators.captchaInputField());
        }
        iosReplaceField(field, captchaText);
        tapRegisterTitleToDismissAutofill();
        dismissKeyboardIfPresent();
      } else {
        type(locators.captchaInputField(), captchaText);
        dismissKeyboardIfPresent();
      }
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
    int waitSec = platform == Platform.ANDROID ? 12 : 5;
    return WaitHelper.isVisibleWithin(driver, locators.captchaInputField(), Duration.ofSeconds(waitSec))
        || isPresent(locators.captchaInputField())
        || isPresent(locators.captchaImageView());
  }

  /** OCR from {@code captchaView} element screenshot (case-sensitive code on screen). */
  public String readCaptchaCodeFromScreen() {
    if (platform == Platform.IOS) {
      tapRegisterTitleToDismissAutofill();
      dismissKeyboardIfPresent();
      WaitHelper.untilTrueOrTimeout(driver, d -> !isSoftwareKeyboardShown(), Duration.ofSeconds(6));
    }
    scrollToFormSection(CAPTCHA_IMAGE_ID, locators.captchaImageView());
    if (platform == Platform.IOS && !isUnobstructedOnIos(locators.captchaImageView())) {
      scrollToFormSection(CAPTCHA_IMAGE_ID, locators.captchaImageView());
    }
    WebElement captchaImage = waitForCaptchaImage();
    String code = "";
    for (int shot = 1; shot <= 3; shot++) {
      byte[] png = captchaImage.getScreenshotAs(OutputType.BYTES);
      code = CaptchaOcrReader.readPngBytes(png);
      if (code.isBlank() && platform == Platform.IOS) {
        byte[] cropped = cropCaptchaFromFullScreenshot(captchaImage);
        if (cropped.length > 0) {
          code = CaptchaOcrReader.readPngBytes(cropped);
        }
      }
      if (!code.isBlank()) {
        return code;
      }
      LOG.warn("CAPTCHA OCR empty on screenshot attempt {}", shot);
      pauseMillis(700);
      captchaImage = waitForCaptchaImage();
    }
    return code;
  }

  private static void pauseMillis(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private WebElement waitForCaptchaImage() {
    try {
      return WaitHelper.visible(driver, locators.captchaImageView(), Duration.ofSeconds(8));
    } catch (org.openqa.selenium.TimeoutException e) {
      return WaitHelper.present(driver, locators.captchaImageView());
    }
  }

  /** iOS element screenshots of CAPTCHA image are sometimes blank; crop the same rect from the screen. */
  private byte[] cropCaptchaFromFullScreenshot(WebElement captchaImage) {
    try {
      byte[] full = driver.getScreenshotAs(OutputType.BYTES);
      java.awt.image.BufferedImage screen =
          javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(full));
      if (screen == null) {
        return new byte[0];
      }
      org.openqa.selenium.Dimension window = driver.manage().window().getSize();
      double scaleX = screen.getWidth() / (double) window.getWidth();
      double scaleY = screen.getHeight() / (double) window.getHeight();
      org.openqa.selenium.Rectangle rect = captchaImage.getRect();
      int x = Math.max(0, (int) Math.round(rect.getX() * scaleX));
      int y = Math.max(0, (int) Math.round(rect.getY() * scaleY));
      int w = Math.min(screen.getWidth() - x, (int) Math.round(rect.getWidth() * scaleX));
      int h = Math.min(screen.getHeight() - y, (int) Math.round(rect.getHeight() * scaleY));
      if (w < 8 || h < 8) {
        return new byte[0];
      }
      java.awt.image.BufferedImage crop = screen.getSubimage(x, y, w, h);
      java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
      javax.imageio.ImageIO.write(crop, "png", out);
      return out.toByteArray();
    } catch (Exception e) {
      LOG.warn("Could not crop CAPTCHA from full screenshot: {}", e.getMessage());
      return new byte[0];
    }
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
    int maxLen = TestConfig.getInt("test.register.captcha.maxLength", 10);
    int maxAttempts = TestConfig.getInt("test.register.captcha.maxAttempts", 8);

    for (int attempt = 1; attempt <= maxAttempts; attempt++) {
      if (attempt > 1) {
        refreshCaptchaImage();
      }
      if (isCaptchaRequired()) {
        String code = manual;
        if (code.isBlank()) {
          code = readCaptchaCodeFromScreen();
          if (code.isBlank()
              || looksLikeKeyboardOcr(code)
              || code.length() < minLen
              || code.length() > maxLen) {
            LOG.warn("CAPTCHA OCR rejected (len {}): {}", code.length(), code);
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
      if (!isRegisterSubmitEnabled()) {
        manual = "";
        continue;
      }
      tapRegisterWhenEnabled();
      waitForSubmitOutcome();
      if (!isStillOnRegisterScreen()) {
        return false;
      }
      String message = readRegistrationFeedbackMessage();
      if (looksLikeDuplicateEmailMessage(message)) {
        LOG.warn("Register rejected duplicate email: {}", message);
        return true;
      }
      LOG.warn("Still on register after submit (likely CAPTCHA): {}", message);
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
    int maxLen = TestConfig.getInt("test.register.captcha.maxLength", 10);
    int maxAttempts = TestConfig.getInt("test.register.captcha.maxAttempts", 8);
    for (int attempt = 1; attempt <= maxAttempts; attempt++) {
      if (attempt > 1) {
        refreshCaptchaImage();
      }
      String code = readCaptchaCodeFromScreen();
      if (code.isBlank()
          || looksLikeKeyboardOcr(code)
          || code.length() < minLen
          || code.length() > maxLen) {
        LOG.warn("CAPTCHA OCR rejected (len {}): {}", code.length(), code);
        continue;
      }
      enterCaptchaIfPresent(code);
      return;
    }
    throw new IllegalStateException("Could not OCR a valid-length CAPTCHA");
  }

  private void tapRegisterWhenEnabled() {
    dismissKeyboardIfPresent();
    if (platform == Platform.IOS) {
      tapRegisterTitleToDismissAutofill();
      WaitHelper.untilTrue(driver, d -> isRegisterSubmitEnabled(), Duration.ofSeconds(90));
      tapIosOrClick(
          WaitHelper.present(driver, locators.registerSubmitButton(), Duration.ofSeconds(10)));
      acceptSystemDialogsIfShown();
      return;
    }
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
      WebElement field = driver.findElement(locators.captchaInputField());
      String text = field.getText();
      if (text == null || text.isBlank()) {
        text = field.getAttribute("value");
      }
      if (text == null) {
        return false;
      }
      String trimmed = text.trim();
      if (platform == Platform.IOS && isIosPlaceholderValue(trimmed)) {
        return false;
      }
      return trimmed.length() >= 4;
    } catch (Exception e) {
      return false;
    }
  }

  private boolean isRegisterSubmitEnabled() {
    try {
      if (platform == Platform.IOS) {
        // MCP: keyboard leaves REGISTER visible=false even after the form is complete.
        dismissKeyboardIfPresent();
      }
      WebElement button = driver.findElement(locators.registerSubmitButton());
      return button.isEnabled();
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
      tapRegisterTitleToDismissAutofill();
      dismissKeyboardIfPresent();
      for (int i = 0; i < 12; i++) {
        if (isUnobstructedOnIos(fallbackLocator)) {
          return;
        }
        try {
          driver.executeScript("mobile: scroll", java.util.Map.of("direction", "down"));
        } catch (Exception ignored) {
          coarseScrollDown();
        }
      }
      return;
    }
    WaitHelper.visible(driver, fallbackLocator);
  }

  private boolean isPresent(By locator) {
    try {
      driver.findElement(locator);
      return true;
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Software keyboard stays up on this simulator ({@code forceSimulatorSoftwareKeyboardPresence}).
   * XCUITest still reports covered controls as present/visible, so OCR would screenshot the keys.
   */
  private boolean isUnobstructedOnIos(By locator) {
    try {
      WebElement element = driver.findElement(locator);
      if (!element.isDisplayed()) {
        return false;
      }
      org.openqa.selenium.Rectangle rect = element.getRect();
      if (rect.getHeight() <= 0 || rect.getWidth() <= 0) {
        return false;
      }
      int keyboardTop = iosKeyboardTop();
      return rect.getY() + rect.getHeight() < keyboardTop - 8;
    } catch (Exception e) {
      return false;
    }
  }

  private int iosKeyboardTop() {
    try {
      var keyboards =
          driver.findElements(io.appium.java_client.AppiumBy.className("XCUIElementTypeKeyboard"));
      for (WebElement keyboard : keyboards) {
        if (keyboard.isDisplayed()) {
          return keyboard.getRect().getY();
        }
      }
    } catch (Exception ignored) {
      // Fall through to key-based detection
    }
    try {
      var keys =
          driver.findElements(
              io.appium.java_client.AppiumBy.iOSNsPredicateString(
                  "type == 'XCUIElementTypeKey'"));
      int minY = Integer.MAX_VALUE;
      for (WebElement key : keys) {
        if (key.isDisplayed()) {
          minY = Math.min(minY, key.getRect().getY());
        }
      }
      if (minY != Integer.MAX_VALUE) {
        return minY;
      }
    } catch (Exception ignored) {
      // No keyboard keys
    }
    return driver.manage().window().getSize().getHeight();
  }

  private static boolean looksLikeKeyboardOcr(String code) {
    if (code == null) {
      return false;
    }
    String normalized = code.toLowerCase();
    return normalized.equals("asdfg")
        || normalized.equals("asdfgh")
        || normalized.equals("qwerty")
        || normalized.equals("zxcvb")
        || normalized.contains("asdf");
  }

  /**
   * Replace field text without Command-A or coordinate swipes. Command-A leaves the simulator
   * keyboard stuck on a modifier; drags across the keyboard hold the S key and append "sssss".
   */
  private void iosReplaceField(WebElement field, String text) {
    field.click();
    dismissIosStrongPasswordPrompt();
    field.clear();
    String current = iosFieldValue(field);
    if (!current.isBlank() && !isIosPlaceholderValue(current)) {
      int deletes = Math.min(current.length() + 4, 48);
      for (int i = 0; i < deletes; i++) {
        field.sendKeys(Keys.BACK_SPACE);
      }
    }
    field.sendKeys(text);
  }

  private String iosFieldValue(WebElement field) {
    try {
      String value = field.getAttribute("value");
      return value == null ? "" : value;
    } catch (Exception e) {
      return "";
    }
  }

  private static boolean isIosPlaceholderValue(String value) {
    return value.equals("Password")
        || value.equals("Email")
        || value.equals("Username (no spaces)")
        || value.equals("Enter the above text");
  }

  private void typePasswordField(By locator, String password) {
    if (platform != Platform.IOS) {
      type(locator, password);
      return;
    }
    revealIosPasswordField(locator);
    dismissIosStrongPasswordPrompt();
    WebElement field;
    try {
      field = WaitHelper.visible(driver, locator, Duration.ofSeconds(8));
    } catch (org.openqa.selenium.TimeoutException e) {
      field = WaitHelper.present(driver, locator);
    }
    iosReplaceField(field, password);
    tapRegisterTitleToDismissAutofill();
    dismissKeyboardIfPresent();
  }

  /** Showing the password turns the field into a normal text field and avoids iOS AutoFill. */
  private void revealIosPasswordField(By locator) {
    try {
      var eyes =
          driver.findElements(io.appium.java_client.AppiumBy.accessibilityId("eyeclose"));
      if (eyes.isEmpty()) {
        return;
      }
      boolean confirm = locator.equals(locators.confirmPasswordField());
      WebElement eye = confirm && eyes.size() > 1 ? eyes.get(1) : eyes.get(0);
      eye.click();
      WaitHelper.untilTrueOrTimeout(
          driver,
          d -> !d.findElements(locator).isEmpty(),
          Duration.ofSeconds(3));
    } catch (Exception ignored) {
      // Eye toggle not present
    }
  }

  private void tapRegisterTitleToDismissAutofill() {
    try {
      driver.findElement(locators.screenTitle()).click();
    } catch (Exception ignored) {
      // Title not tappable
    }
  }

  private void dismissIosStrongPasswordPrompt() {
    if (platform != Platform.IOS) {
      return;
    }
    for (String pred :
        new String[] {
          "label == 'Not Now'",
          "name == 'Not Now'",
          "label == 'Choose My Own Password'",
          "label CONTAINS 'Choose My Own'"
        }) {
      try {
        var matches = driver.findElements(io.appium.java_client.AppiumBy.iOSNsPredicateString(pred));
        if (!matches.isEmpty()) {
          matches.get(0).click();
          return;
        }
      } catch (Exception ignored) {
        // Prompt not shown
      }
    }
  }

  private void coarseScrollDown() {
    try {
      if (platform == Platform.IOS) {
        driver.executeScript("mobile: scroll", java.util.Map.of("direction", "down"));
      } else {
        driver.executeScript(
            "mobile: scrollGesture",
            java.util.Map.of(
                "left",
                100,
                "top",
                400,
                "width",
                500,
                "height",
                900,
                "direction",
                "down",
                "percent",
                0.8));
      }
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

  private boolean isIosTermsDocumentVisible() {
    return isPresent(IOS_TERMS_TITLE) || isPresent(IOS_TERMS_ACCEPT);
  }

  /**
   * Accept stays disabled until the user reaches the end of the document ({@code down arrow}).
   */
  private void acceptIosTermsDocument() {
    for (int i = 0; i < 16; i++) {
      try {
        WebElement accept = driver.findElement(IOS_TERMS_ACCEPT);
        if (accept.isEnabled()) {
          accept.click();
          WaitHelper.untilTrueOrTimeout(
              driver, d -> !isIosTermsDocumentVisible(), Duration.ofSeconds(8));
          return;
        }
      } catch (Exception ignored) {
        // Accept not in tree yet
      }
      try {
        var arrows = driver.findElements(IOS_TERMS_DOWN_ARROW);
        if (!arrows.isEmpty()) {
          arrows.get(0).click();
        }
      } catch (Exception ignored) {
        // Keep trying Accept
      }
    }
    throw new IllegalStateException("Terms Accept stayed disabled after scrolling the document");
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