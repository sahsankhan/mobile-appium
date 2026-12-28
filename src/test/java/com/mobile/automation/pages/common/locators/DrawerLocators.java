package com.mobile.automation.pages.common.locators;

import org.openqa.selenium.By;

public interface DrawerLocators {

  By drawerUserName();

  By settingsEntry();

  By drawerCategoryList();

  By logOutRow();

  /** Visible "Log Out" label when {@code llLogOut} is absent. */
  By logOutLabel();

  /** Drawer category row title (e.g. Seller Area). */
  By drawerCategoryTitle(String title);

  /** Expanded child under a category (e.g. Store Information). */
  By drawerExpandedItem(String label);
}