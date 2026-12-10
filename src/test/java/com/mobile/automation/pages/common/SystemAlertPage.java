package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidSystemAlertLocators;
import com.mobile.automation.pages.common.locators.SystemAlertLocators;
import com.mobile.automation.pages.ios.locators.IosSystemAlertLocators;
import io.appium.java_client.AppiumDriver;
import org.junit.jupiter.api.Assertions;

public class SystemAlertPage extends BasePage {

  private final SystemAlertLocators locators;

  public SystemAlertPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidSystemAlertLocators();
          case IOS -> new IosSystemAlertLocators();
        };
  }

  public void waitForAlertMessageContaining(String substring) {
    waitVisible(locators.alertMessage());
    String text = driver.findElement(locators.alertMessage()).getText();
    Assertions.assertTrue(
        text != null && text.toLowerCase().contains(substring.toLowerCase()),
        "Expected alert containing '"
            + substring
            + "' but was: "
            + text);
  }

  public void dismissAlertWithCancel() {
    tap(locators.alertNegativeButton());
  }
}