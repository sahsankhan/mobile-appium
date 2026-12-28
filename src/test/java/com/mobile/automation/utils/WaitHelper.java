package com.mobile.automation.utils;

import com.mobile.automation.config.TestConfig;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.function.Function;

public final class WaitHelper {

  private static final Duration DEFAULT_POLL = Duration.ofMillis(250);

  private WaitHelper() {}

  public static WebDriverWait wait(AppiumDriver driver) {
    int seconds = TestConfig.getInt("element.timeout.seconds", 60);
    return new WebDriverWait(driver, Duration.ofSeconds(seconds));
  }

  public static WebElement visible(AppiumDriver driver, By locator) {
    return visible(driver, locator, Duration.ofSeconds(TestConfig.getInt("element.timeout.seconds", 60)));
  }

  public static WebElement visible(AppiumDriver driver, By locator, Duration timeout) {
    return new WebDriverWait(driver, timeout)
        .ignoring(StaleElementReferenceException.class)
        .until(
            d -> {
              BlockingDialogHelper.dismissAnrIfPresent(driver);
              try {
                WebElement element = d.findElement(locator);
                return element.isDisplayed() ? element : null;
              } catch (Exception ignored) {
                return null;
              }
            });
  }

  public static boolean isVisibleWithin(AppiumDriver driver, By locator, Duration timeout) {
    try {
      visible(driver, locator, timeout);
      return true;
    } catch (TimeoutException e) {
      return false;
    }
  }

  public static WebElement clickable(AppiumDriver driver, By locator) {
    return clickableAny(driver, Duration.ofSeconds(TestConfig.getInt("element.timeout.seconds", 60)), locator);
  }

  public static WebElement present(AppiumDriver driver, By locator) {
    return wait(driver).until(ExpectedConditions.presenceOfElementLocated(locator));
  }

  public static WebElement present(AppiumDriver driver, By locator, Duration timeout) {
    return new WebDriverWait(driver, timeout).until(ExpectedConditions.presenceOfElementLocated(locator));
  }

  public static boolean isPresentWithin(AppiumDriver driver, By locator, Duration timeout) {
    try {
      new WebDriverWait(driver, timeout).until(ExpectedConditions.presenceOfElementLocated(locator));
      return true;
    } catch (TimeoutException e) {
      return false;
    }
  }

  public static void gone(AppiumDriver driver, By locator, Duration timeout) {
    new WebDriverWait(driver, timeout)
        .until(
            d -> {
              BlockingDialogHelper.dismissAnrIfPresent(driver);
              try {
                return !d.findElement(locator).isDisplayed();
              } catch (Exception gone) {
                return true;
              }
            });
  }

  public static WebElement enabledAndClickable(AppiumDriver driver, By locator, Duration timeout) {
    return new WebDriverWait(driver, timeout)
        .ignoring(StaleElementReferenceException.class)
        .until(
            d -> {
              BlockingDialogHelper.dismissAnrIfPresent(driver);
              try {
                WebElement element = d.findElement(locator);
                if (!element.isDisplayed() || !element.isEnabled()) {
                  return null;
                }
                return element;
              } catch (StaleElementReferenceException stale) {
                return null;
              }
            });
  }

  /** Explicit wait with polling — use instead of {@code Thread.sleep}. */
  public static void untilTrue(
      AppiumDriver driver, Function<AppiumDriver, Boolean> condition, Duration timeout) {
    untilTrue(driver, condition, timeout, DEFAULT_POLL);
  }

  public static void untilTrue(
      AppiumDriver driver,
      Function<AppiumDriver, Boolean> condition,
      Duration timeout,
      Duration polling) {
    new WebDriverWait(driver, timeout)
        .pollingEvery(polling)
        .until(
            d -> {
              BlockingDialogHelper.dismissAnrIfPresent(driver);
              return Boolean.TRUE.equals(condition.apply(driver));
            });
  }

  public static boolean untilTrueOrTimeout(
      AppiumDriver driver, Function<AppiumDriver, Boolean> condition, Duration timeout) {
    try {
      untilTrue(driver, condition, timeout);
      return true;
    } catch (TimeoutException e) {
      return false;
    }
  }

  /** Waits until any locator becomes visible (or timeout). */
  public static boolean waitForAnyVisible(
      AppiumDriver driver, Duration timeout, By... locators) {
    return untilTrueOrTimeout(
        driver,
        d -> {
          for (By locator : locators) {
            if (isDisplayed(d, locator)) {
              return true;
            }
          }
          return false;
        },
        timeout);
  }

  /** First locator that is displayed within timeout, or empty. */
  public static java.util.Optional<By> firstVisibleLocator(
      AppiumDriver driver, Duration timeout, By... locators) {
    boolean found =
        untilTrueOrTimeout(
            driver,
            d -> {
              for (By locator : locators) {
                if (isDisplayed(d, locator)) {
                  return true;
                }
              }
              return false;
            },
            timeout);
    if (!found) {
      return java.util.Optional.empty();
    }
    for (By locator : locators) {
      if (isDisplayed(driver, locator)) {
        return java.util.Optional.of(locator);
      }
    }
    return java.util.Optional.empty();
  }

  public static WebElement clickableAny(AppiumDriver driver, Duration timeout, By... locators) {
    return new WebDriverWait(driver, timeout)
        .ignoring(StaleElementReferenceException.class)
        .until(
            d -> {
              BlockingDialogHelper.dismissAnrIfPresent(driver);
              for (By locator : locators) {
                try {
                  WebElement element = d.findElement(locator);
                  if (element.isDisplayed() && element.isEnabled()) {
                    return element;
                  }
                } catch (Exception ignored) {
                  // try next candidate
                }
              }
              return null;
            });
  }

  private static boolean isDisplayed(AppiumDriver driver, By locator) {
    try {
      return driver.findElement(locator).isDisplayed();
    } catch (Exception e) {
      return false;
    }
  }
}