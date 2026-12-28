package com.mobile.automation.pages.android.locators;

import com.mobile.automation.pages.common.locators.DrawerLocators;
import org.openqa.selenium.By;

public class AndroidDrawerLocators implements DrawerLocators {

  private static final String PKG = "com.bynfor.dev";

  @Override
  public By drawerUserName() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/tvUserName");
  }

  @Override
  public By settingsEntry() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/tvSetting");
  }

  @Override
  public By drawerCategoryList() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/rv_category");
  }

  @Override
  public By logOutRow() {
    return AndroidLocatorSupport.resourceId(PKG + ":id/llLogOut");
  }

  @Override
  public By logOutLabel() {
    return AndroidLocatorSupport.uiAutomator(
        "new UiSelector().textContains(\"Log Out\")");
  }

  @Override
  public By drawerCategoryTitle(String title) {
    return AndroidLocatorSupport.uiAutomator(
        "new UiSelector().resourceId(\""
            + PKG
            + ":id/listTitle\").text(\""
            + escape(title)
            + "\")");
  }

  @Override
  public By drawerExpandedItem(String label) {
    return AndroidLocatorSupport.uiAutomator(
        "new UiSelector().resourceId(\""
            + PKG
            + ":id/expandedListItem\").text(\""
            + escape(label)
            + "\")");
  }

  private static String escape(String value) {
    return value.replace("\\", "\\\\").replace("\"", "\\\"");
  }
}