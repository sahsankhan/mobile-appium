package com.mobile.automation.pages.common.locators;

import org.openqa.selenium.By;

public interface AgeVerificationLocators {

  By dialogTitle();

  By yearSpinner();

  By confirmYesButton();

  By yearListOption(String year);
}