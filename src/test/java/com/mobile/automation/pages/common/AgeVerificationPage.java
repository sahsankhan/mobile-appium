package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidAgeVerificationLocators;
import com.mobile.automation.pages.common.locators.AgeVerificationLocators;
import com.mobile.automation.pages.ios.locators.IosAgeVerificationLocators;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import org.openqa.selenium.By;

public class AgeVerificationPage extends BasePage {

  private static final String QA_BIRTH_YEAR = "1990";

  private final Platform platform;
  private final AgeVerificationLocators locators;

  public AgeVerificationPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.platform = platform;
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidAgeVerificationLocators();
          case IOS -> new IosAgeVerificationLocators();
        };
  }

  public void completeIfDisplayed() {
    if (!WaitHelper.isVisibleWithin(driver, locators.dialogTitle(), Duration.ofSeconds(3))) {
      return;
    }
  if (!driver.findElement(locators.dialogTitle()).getText().contains("Age Verification")) {
      return;
    }
    tap(locators.yearSpinner());
    selectBirthYear(QA_BIRTH_YEAR);
    tap(locators.confirmYesButton());
    new BuyerShippingProfilePage(driver, platform).completeMinimalShippingProfileIfPrompted();
    dismissUpdateInfoIfPresent();
  }

  private void selectBirthYear(String year) {
    By option = locators.yearListOption(year);
    if (!WaitHelper.isVisibleWithin(driver, option, Duration.ofSeconds(2)) && platform == Platform.ANDROID) {
      driver.findElement(
          io.appium.java_client.AppiumBy.androidUIAutomator(
              "new UiScrollable(new UiSelector().className(\"android.widget.ListView\"))"
                  + ".scrollIntoView(new UiSelector().text(\""
                  + year
                  + "\"));"));
    }
    tap(locators.yearListOption(year));
  }

  private void dismissUpdateInfoIfPresent() {
    By close = org.openqa.selenium.By.id("com.bynfor.dev:id/ib_close");
    if (WaitHelper.isVisibleWithin(driver, close, Duration.ofSeconds(5))) {
      tap(close);
    }
  }
}