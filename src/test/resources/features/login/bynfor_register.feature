@regression @android @ios
Feature: Bynfor register (create account)
  As a new user
  I want to open the registration form from login
  So that I can create an individual account

  Scenario: Register screen shows individual sign-up fields
    Given the mobile application is launched
    And the Bynfor login screen is displayed
    When I open the Bynfor register screen from login
    Then the create account screen should show the individual registration form
    And I close the register screen
    Then the login screen should show email and password fields