package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidLogoutDialogLocators;
import com.mobile.automation.pages.common.locators.LogoutDialogLocators;
import com.mobile.automation.pages.ios.locators.IosLogoutDialogLocators;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;

public class LogoutDialogPage extends BasePage {

  private final LogoutDialogLocators locators;

  public LogoutDialogPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidLogoutDialogLocators();
          case IOS -> new IosLogoutDialogLocators();
        };
  }

  public void confirmLogOut() {
    WaitHelper.visible(driver, locators.title(), Duration.ofSeconds(10));
    tap(locators.confirmYes());
    WaitHelper.gone(driver, locators.title(), Duration.ofSeconds(20));
  }
}