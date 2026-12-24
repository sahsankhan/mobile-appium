package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.AgeVerificationLocators;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class AndroidAgeVerificationLocators implements AgeVerificationLocators {

  private static final String PKG = "com.bynfor.dev";

  @Override
  public By dialogTitle() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/tvTitle");
  }

  @Override
  public By yearSpinner() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/spAge");
  }

  @Override
  public By confirmYesButton() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/btnYes");
  }

  @Override
  public By yearListOption(String year) {
    return AppiumBy.androidUIAutomator(
        "new UiSelector().resourceId(\"android:id/text1\").text(\""
            + year.replace("\"", "\\\"")
            + "\")");
  }
}