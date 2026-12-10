package com.mobile.automation.pages.common.locators;

import org.openqa.selenium.By;

/** Locators for generic app shell / launch checks. */
public interface AppShellLocators {

  /** Optional anchor text shown after launch (smoke). Override per app. */
  By readyStateAnchor();
}