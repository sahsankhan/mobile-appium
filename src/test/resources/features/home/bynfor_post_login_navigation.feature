@regression @android @ios @smoke @signed-in @qa-suite-mobile-native
Feature: Bynfor post-login navigation
  Signed-in flows explored via appium-mcp (home, bottom nav, drawer, account).

  Background:
    Given the mobile application is launched
    And I am signed in with the last registered test account

  Scenario: Browse home and account tabs
    Then the Bynfor home screen should be displayed
    When I open the Account tab from the bottom navigation
    Then the account profile should show my username
    When I open the Home tab from the bottom navigation
    Then the Bynfor home screen should be displayed

  Scenario: Open navigation drawer and settings
    When I open the Bynfor navigation drawer
    And I open Settings from the drawer
    Then the settings list should be displayed