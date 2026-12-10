package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.pages.android.locators.AndroidSettingsLocators;
import com.mobile.automation.pages.common.locators.SettingsLocators;
import com.mobile.automation.pages.ios.locators.IosSettingsLocators;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumDriver;

public class SettingsPage extends BasePage {

  private final SettingsLocators locators;

  public SettingsPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.locators =
        switch (platform) {
          case ANDROID -> new AndroidSettingsLocators();
          case IOS -> new IosSettingsLocators();
        };
  }

  public void waitForSettingsList() {
    WaitHelper.visible(driver, locators.settingsList());
  }
}