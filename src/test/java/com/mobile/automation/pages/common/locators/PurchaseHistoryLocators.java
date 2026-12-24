package com.mobile.automation.pages.common.locators;

import org.openqa.selenium.By;

public interface PurchaseHistoryLocators {

  By screenTitle();

  By statusTabStrip();

  By statusTab(String label);

  By ordersViewPager();

  By emptyStateMessage();
}