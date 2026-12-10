package com.mobile.automation.pages.common.locators;

import org.openqa.selenium.By;

/** Post-register "Welcome" overlay (congratulations dialog on home). */
public interface PostRegistrationWelcomeLocators {

  /** Tier 2 when the dialog exposes it (often not visible to UiAutomator on this sheet). */
  By continueButtonResourceId();

  /** Tier 5 — primary tap target on the dev welcome sheet. */
  By continueByVisibleText();

  /** Tier 5 — detects the overlay when resource ids are missing from the hierarchy. */
  By welcomeSuccessMessage();

  By welcomeTitle();

  /** Same id as register close on Android ({@code ib_close}). */
  By closeButton();
}