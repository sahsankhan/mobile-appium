package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.SystemAlertLocators;
import org.openqa.selenium.By;

public class AndroidSystemAlertLocators implements SystemAlertLocators {

  @Override
  public By alertMessage() {
    return AndroidLocatorSupport.resourceId("android:id/message");
  }

  @Override
  public By alertPositiveButton() {
    return AndroidLocatorSupport.resourceId("android:id/button1");
  }

  @Override
  public By alertNegativeButton() {
    return AndroidLocatorSupport.resourceId("android:id/button2");
  }
}