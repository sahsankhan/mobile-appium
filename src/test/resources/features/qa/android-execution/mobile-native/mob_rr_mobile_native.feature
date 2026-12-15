@qa-android @android @regression @qa-suite-mobile-native
Feature: Android Execution — Mobile Native
  Maps to Android Execution tab, Suite = Mobile Native.

  @MOB-RR-129
  Scenario: MOB-RR-129 Logout and relaunch returns to login without preserving session
    Given the mobile application is launched
    And I am signed in with the last registered test account
    Then the Bynfor home screen should be displayed
    When I log out from the Bynfor app
    And I terminate and relaunch the Bynfor application
    Then the login screen should show email and password fields

  @MOB-RR-139
  Scenario: MOB-RR-139 Critical auth controls are visible on the login screen
    Given the mobile application is launched
    And the Bynfor login screen is displayed
    Then critical Bynfor login controls should be visible and usable

  @MOB-RR-139
  Scenario: MOB-RR-139 Primary bottom navigation tabs open without losing the nav shell
    Given the mobile application is launched
    And I am signed in with the last registered test account
    When I browse each primary bottom navigation tab
    Then the bottom navigation bar should remain available

  @MOB-RR-131
  Scenario: MOB-RR-131 Background and resume keeps signed-in home session
    Given the mobile application is launched
    And I am signed in with the last registered test account
    When I send the Bynfor application to the background for 3 seconds
    Then the Bynfor home screen should be displayed

  @MOB-RR-130
  Scenario: MOB-RR-130 Relaunch during signed-in session keeps app usable
    Given the mobile application is launched
    And I am signed in with the last registered test account
    When I terminate and relaunch the Bynfor application
    Then the application should resume without crashing

  @MOB-RR-132
  Scenario: MOB-RR-132 Force-close during checkout cart keeps app usable
    Given I am signed in with the last registered test account
    When I open instant buy listings from the home feed
    And I open the first instant buy product from the listings
    When I tap buy now on the product details screen
    And I terminate and relaunch the Bynfor application
    Then the application should resume without crashing

  @MOB-RR-133
  Scenario: MOB-RR-133 Airplane mode toggle and relaunch recovers app shell
    Given I am signed in with the last registered test account
    When I toggle airplane mode briefly during a signed-in session
    Then the application should resume without crashing

  @MOB-RR-134
  Scenario: MOB-RR-134 Deep link opens Bynfor without crashing
    Given the mobile application is launched
    When I open the Bynfor app via deep link "https://bynfor.com"
    Then the application should resume without crashing

  @MOB-RR-135
  Scenario: MOB-RR-135 Store picture update respects camera permission state
    Given I am signed in with the last registered test account
    And Android camera permission is denied for the Bynfor app
    When I open the Bynfor navigation drawer
    And I open seller store information from the drawer
    And I request to update the store picture on store information
    Then an Android permission prompt or media picker should appear

  @MOB-RR-136
  Scenario: MOB-RR-136 Live Chat tab loads under denied microphone permission
    Given I am signed in with the last registered test account
    And Android microphone permission is denied for the Bynfor app
    When I open the Live Chat tab and return to home
    Then the Bynfor home screen should be displayed

  @MOB-RR-137
  Scenario: MOB-RR-137 Moments tab loads and returns to home after overlay dismiss
    Given I am signed in with the last registered test account
    When I open the Moments tab and dismiss promotional overlays
    Then the Bynfor home screen should be displayed

  @MOB-RR-138
  Scenario: MOB-RR-138 Deep link after Buy Now keeps app shell stable
    Given I am signed in with the last registered test account
    When I open instant buy listings from the home feed
    And I open the first instant buy product from the listings
    When I tap buy now on the product details screen
    And I open the Bynfor app via deep link "https://bynfor.com"
    Then the application should resume without crashing

  @MOB-RR-140
  Scenario: MOB-RR-140 Product sale deadline displays server-relative countdown
    Given I am signed in with the last registered test account
    When I open instant buy listings from the home feed
    And I open the first instant buy product from the listings
    Then the product sale deadline should be visible on details