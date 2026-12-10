package com.mobile.automation.pages.common.locators;

import org.openqa.selenium.By;

public interface HomeLocators {

  By productSearchField();

  By hamburgerMenuButton();

  By bottomNavHome();

  By bottomNavAccount();

  By bottomNavMoments();

  By bottomNavLiveChat();

  By bottomNavSelectedLabel(String label);

  By siteTabByLabel(String label);

  By firstFeaturedProductCard();
}