@smoke @regression @android @ios @qa-suite-mobile-native @MOB-RR-139
Feature: Bynfor login screen
  As a user
  I want to see the sign-in form after launch
  So that I can authenticate into the app

  Scenario: Login form is shown after app launch
    Given the mobile application is launched
    And the Bynfor login screen is displayed
    Then the login screen should show email and password fields