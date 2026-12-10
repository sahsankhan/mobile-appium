package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.config.TestConfig;
import com.mobile.automation.pages.android.locators.AndroidPostRegistrationWelcomeLocators;
import com.mobile.automation.pages.common.locators.PostRegistrationWelcomeLocators;
import com.mobile.automation.pages.ios.locators.IosPostRegistrationWelcomeLocators;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PostRegistrationWelcomePage extends BasePage {

  private static final Logger LOG = LoggerFactory.getLogger(PostRegistrationWelcomePage.class);

  private final PostRegistrationWelcomeLocators locators;

  public PostRegistrationWelcomePage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidPostRegistrationWelcomeLocators();
          case IOS -> new IosPostRegistrationWelcomeLocators();
        };
  }

  public boolean isWelcomeVisible() {
    return isAnyVisible(
        Duration.ofSeconds(2),
        locators.welcomeSuccessMessage(),
        locators.continueByVisibleText(),
        locators.welcomeTitle(),
        locators.continueButtonResourceId());
  }

  /** Wait for welcome/home after register submit, then tap Continue (or close). */
  public void handleAfterSuccessfulRegistration() {
    waitUntilWelcomeOrHome();
    if (!isWelcomeVisible()) {
      return;
    }
    dismissWelcomeOverlay();
  }

  public void dismissIfPresent() {
    if (!isWelcomeVisible()) {
      if (WaitHelper.isVisibleWithin(driver, locators.continueByVisibleText(), Duration.ofSeconds(8))) {
        dismissWelcomeOverlay();
      }
      return;
    }
    dismissWelcomeOverlay();
  }

  private void dismissWelcomeOverlay() {
    LOG.info("Dismissing post-registration Welcome dialog");
    List<By> continueTargets =
        List.of(
            locators.continueByVisibleText(),
            locators.continueButtonResourceId());
    for (By target : continueTargets) {
      if (tryClick(target)) {
        waitUntilWelcomeGone();
        return;
      }
    }
    if (tryClick(locators.closeButton())) {
      waitUntilWelcomeGone();
      return;
    }
    throw new IllegalStateException(
        "Welcome overlay is visible but Continue/close could not be tapped — see target/screenshots/");
  }

  private void waitUntilWelcomeOrHome() {
    Duration timeout = Duration.ofSeconds(TestConfig.getInt("post.register.wait.seconds", 90));
    boolean reached =
        WaitHelper.untilTrueOrTimeout(
            driver, d -> isWelcomeVisible() || isHomeVisibleWithoutWelcome(), timeout);
    if (!reached && !isWelcomeVisible()) {
      throw new IllegalStateException(
          "Register submit did not reach Welcome or home within "
              + timeout.getSeconds()
              + "s (see target/screenshots/)");
    }
  }

  private boolean isHomeVisibleWithoutWelcome() {
    if (isWelcomeVisible()) {
      return false;
    }
    By homeAnchor = signedInHomeAnchor();
    return WaitHelper.isVisibleWithin(driver, homeAnchor, Duration.ofSeconds(1));
  }

  private void waitUntilWelcomeGone() {
    try {
      WaitHelper.gone(driver, locators.welcomeSuccessMessage(), Duration.ofSeconds(20));
    } catch (Exception ignored) {
      // Title/text may differ after dismiss
    }
    if (isWelcomeVisible()) {
      dismissViaCloseIfStillVisible();
    }
  }

  public void dismissViaCloseIfStillVisible() {
    if (isWelcomeVisible() && tryClick(locators.closeButton())) {
      WaitHelper.gone(driver, locators.welcomeSuccessMessage(), Duration.ofSeconds(10));
    }
  }

  private boolean tryClick(By locator) {
    try {
      if (!WaitHelper.isVisibleWithin(driver, locator, Duration.ofSeconds(5))) {
        return false;
      }
      WebElement element = WaitHelper.visible(driver, locator, Duration.ofSeconds(5));
      try {
        WaitHelper.clickable(driver, locator).click();
      } catch (Exception notClickable) {
        tapWithGestureFallback(element);
      }
      return true;
    } catch (Exception e) {
      LOG.debug("Could not click {}: {}", locator, e.getMessage());
      return false;
    }
  }

  private void tapWithGestureFallback(WebElement element) {
    try {
      element.click();
    } catch (Exception clickFailed) {
      Map<String, Object> params = new HashMap<>();
      params.put("elementId", ((RemoteWebElement) element).getId());
      driver.executeScript("mobile: clickGesture", params);
    }
  }

  private boolean isAnyVisible(Duration timeout, By... locatorsToCheck) {
    long perLocatorMs = Math.max(500, timeout.toMillis() / locatorsToCheck.length);
    Duration each = Duration.ofMillis(perLocatorMs);
    for (By locator : locatorsToCheck) {
      if (WaitHelper.isVisibleWithin(driver, locator, each)) {
        return true;
      }
    }
    return false;
  }

  private By signedInHomeAnchor() {
    String id =
        TestConfig.get("post.login.anchor.resource.id", "com.bynfor.dev:id/edt_product_search");
    return AppiumBy.id(id);
  }

}