package com.mobile.automation.pages.common.locators;

/**
 * Documents locator priority for reviews. See docs/LOCATOR_STRATEGY.md and .cursor/rules/locator-strategy.mdc.
 */
public final class LocatorTiers {

  public static final int ACCESSIBILITY_ID = 1;
  public static final int RESOURCE_OR_TEST_ID = 2;
  public static final int EXACT_NAME_OR_LABEL = 3;
  public static final int STRUCTURED_PREDICATE = 4;
  public static final int TEXT_OR_XPATH = 5;

  private LocatorTiers() {}
}