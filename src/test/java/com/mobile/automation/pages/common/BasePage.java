package com.mobile.automation.pages.common;

import com.mobile.automation.config.TestConfig;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.ios.IOSDriver;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public abstract class BasePage {

  protected final AppiumDriver driver;

  protected BasePage(AppiumDriver driver) {
    this.driver = driver;
  }

  protected void tap(By locator) {
    // iOS XCUITest often marks visible buttons (nav close, static links) as not enabled;
    // elementToBeClickable then times out even though the control is on screen.
    try {
      tapIosOrClick(WaitHelper.visible(driver, locator));
    } catch (org.openqa.selenium.TimeoutException e) {
      tapIosOrClick(WaitHelper.present(driver, locator));
    }
  }

  protected void tapPresent(By locator) {
    tapIosOrClick(WaitHelper.present(driver, locator));
  }

  protected void waitPresent(By locator) {
    WaitHelper.present(driver, locator);
  }

  protected void type(By locator, String text) {
    WebElement field;
    try {
      field = WaitHelper.visible(driver, locator);
    } catch (org.openqa.selenium.TimeoutException e) {
      field = WaitHelper.present(driver, locator);
    }
    field.click();
    field.clear();
    field.sendKeys(text);
  }

  protected void waitVisible(By locator) {
    WaitHelper.visible(driver, locator);
  }

  protected boolean isVisible(By locator) {
    try {
      return driver.findElement(locator).isDisplayed();
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Maven sessions use {@code noReset=false}, so iOS notification permission and User-Generated
   * Content Terms can cover Home / Login. Agree is often a StaticText with {@code visible=0};
   * plain {@code click()} is a no-op — use {@code mobile: tap}. {@code simctl privacy} can leave
   * SpringBoard in front.
   */
  protected void dismissIosBlockingAlerts() {
    if (!(driver instanceof IOSDriver)) {
      return;
    }
    for (int i = 0; i < 6; i++) {
      boolean dismissed = false;
      dismissed |= forceTapIfPresent(AppiumBy.accessibilityId("Don't Allow"));
      dismissed |= forceTapIfPresent(AppiumBy.accessibilityId("Don’t Allow"));
      dismissed |=
          forceTapIfPresent(
              AppiumBy.iOSNsPredicateString(
                  "(label CONTAINS 'Don' OR name CONTAINS 'Don') AND (label CONTAINS 'Allow' OR"
                      + " name CONTAINS 'Allow')"));
      dismissed |= forceTapIfPresent(AppiumBy.accessibilityId("Agree"));
      dismissed |=
          forceTapIfPresent(
              AppiumBy.iOSNsPredicateString("name == 'Agree' OR label == 'Agree'"));
      // Moments age gate blocks the tab and bottom nav until Yes is tapped.
      if (!driver
          .findElements(
              AppiumBy.iOSNsPredicateString(
                  "name CONTAINS '13 years' OR label CONTAINS '13 years'"))
          .isEmpty()) {
        dismissed |= forceTapIfPresent(AppiumBy.accessibilityId("Yes"));
        dismissed |=
            forceTapIfPresent(
                AppiumBy.iOSNsPredicateString("name == 'Yes' OR label == 'Yes'"));
      }
      // Backend outage modal over Home/drawer — blocks Menu / Selling Area until dismissed.
      if (!driver
          .findElements(
              AppiumBy.iOSNsPredicateString(
                  "name CONTAINS 'having trouble' OR label CONTAINS 'having trouble' OR name"
                      + " CONTAINS 'Our system' OR label CONTAINS 'Our system'"))
          .isEmpty()) {
        dismissed |= forceTapIfPresent(AppiumBy.accessibilityId("ok"));
        dismissed |=
            forceTapIfPresent(
                AppiumBy.iOSNsPredicateString(
                    "name == 'ok' OR label == 'ok' OR name == 'OK' OR label == 'OK'"));
      }
      try {
        // Permission alerts: dismiss = Don't Allow. Accept would grant notifications.
        driver.switchTo().alert().dismiss();
        dismissed = true;
      } catch (Exception ignored) {
        try {
          driver.switchTo().alert().accept();
          dismissed = true;
        } catch (Exception ignored2) {
          // Not a native XCUIAlert
        }
      }
      if (!dismissed) {
        break;
      }
    }
    bringIosAppToForegroundIfNeeded();
  }

  /** True while Content Terms / login modal is covering the guest or signed-in shell. */
  protected boolean isIosLoginOrTermsOverlayPresent() {
    if (!(driver instanceof IOSDriver)) {
      return false;
    }
    if (!driver
        .findElements(
            AppiumBy.iOSNsPredicateString(
                "name CONTAINS 'User-Generated Content' OR label CONTAINS 'User-Generated"
                    + " Content'"))
        .isEmpty()) {
      return true;
    }
    // Login is a modal over Home — Menu/Search stay in the tree underneath. Prefer auth controls.
    return !driver.findElements(AppiumBy.accessibilityId("Login")).isEmpty()
        || !driver.findElements(AppiumBy.accessibilityId("Register")).isEmpty()
        || !driver
            .findElements(
                AppiumBy.iOSNsPredicateString(
                    "name == 'Forgot Username or Password?' OR name == 'Remember Me' OR"
                        + " placeholderValue == 'Enter Username / Email' OR placeholderValue =="
                        + " 'Enter Password'"))
            .isEmpty();
  }

  /** {@code xcrun simctl privacy} often kills the app and leaves SpringBoard in front. */
  protected void bringIosAppToForegroundIfNeeded() {
    if (!(driver instanceof IOSDriver ios)) {
      return;
    }
    boolean springBoard =
        !driver.findElements(AppiumBy.accessibilityId("Bynfor DEV")).isEmpty()
            || !driver
                .findElements(
                    AppiumBy.iOSNsPredicateString(
                        "type == 'XCUIElementTypeIcon' AND name CONTAINS 'Bynfor'"))
                .isEmpty();
    if (!springBoard) {
      return;
    }
    String bundle = TestConfig.get("ios.bundle.id");
    if (!bundle.isBlank()) {
      ios.activateApp(bundle);
    }
  }

  protected void tapPresent(By locator, Duration timeout) {
    tapIosOrClick(WaitHelper.present(driver, locator, timeout));
  }

  /**
   * iOS {@code click()} can block until {@code newCommandTimeout} (Moments Yes). Prefer {@code
   * mobile: tap} and never wait on a hung click.
   */
  protected void tapIosOrClick(WebElement element) {
    if (driver instanceof IOSDriver) {
      try {
        String id = ((org.openqa.selenium.remote.RemoteWebElement) element).getId();
        driver.executeScript("mobile: tap", java.util.Map.of("elementId", id));
        return;
      } catch (Exception ignored) {
        try {
          var rect = element.getRect();
          driver.executeScript(
              "mobile: tap",
              java.util.Map.of(
                  "x", rect.getX() + rect.getWidth() / 2,
                  "y", rect.getY() + rect.getHeight() / 2));
          return;
        } catch (Exception ignored2) {
          // Fall through to click as last resort on Android-like failures
        }
      }
    }
    element.click();
  }

  private boolean forceTapIfPresent(By locator) {
    try {
      var matches = driver.findElements(locator);
      if (matches.isEmpty()) {
        return false;
      }
      tapIosOrClick(matches.get(0));
      return true;
    } catch (Exception e) {
      return false;
    }
  }

  protected void dismissKeyboardIfPresent() {
    if (!isSoftwareKeyboardShown()) {
      return;
    }
    try {
      driver.executeScript("mobile: hideKeyboard");
    } catch (Exception ignored) {
      // iOS register form: "Did not know how to dismiss the keyboard."
    }
    if (!isSoftwareKeyboardShown()) {
      return;
    }
    tapIosKeyboardReturn();
  }

  protected boolean isSoftwareKeyboardShown() {
    try {
      Object shown = driver.executeScript("mobile: isKeyboardShown");
      return Boolean.TRUE.equals(shown);
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * iOS software keyboard on this form dismisses with Return, not {@code mobile: hideKeyboard}.
   */
  private void tapIosKeyboardReturn() {
    try {
      var returns =
          driver.findElements(
              AppiumBy.iOSNsPredicateString(
                  "type == 'XCUIElementTypeButton' AND (name == 'Return' OR label == 'Return')"));
      if (!returns.isEmpty()) {
        returns.get(0).click();
      }
    } catch (Exception ignored) {
      // Return key not present
    }
  }
}