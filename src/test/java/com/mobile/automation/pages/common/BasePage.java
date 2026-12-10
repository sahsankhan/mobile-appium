package com.mobile.automation.pages.common;

import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public abstract class BasePage {

  protected final AppiumDriver driver;

  protected BasePage(AppiumDriver driver) {
    this.driver = driver;
  }

  protected void tap(By locator) {
    WaitHelper.clickable(driver, locator).click();
  }

  protected void type(By locator, String text) {
    WebElement field = WaitHelper.visible(driver, locator);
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

  protected void dismissKeyboardIfPresent() {
    try {
      driver.executeScript("mobile: hideKeyboard");
    } catch (Exception ignored) {
      // No keyboard or unsupported
    }
  }
}