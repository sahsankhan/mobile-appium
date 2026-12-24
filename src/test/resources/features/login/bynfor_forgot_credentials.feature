@regression @android @ios @forgot-credentials
Feature: Bynfor forgot username or password
  As a user who forgot credentials
  I want to start recovery from login
  So that I can reset my username or password

  Scenario: Forgot username flow opens reset screen
    Given the mobile application is launched
    And the Bynfor login screen is displayed
    When I open forgot username or password from login
    Then the forgot credentials chooser should be displayed
    When I choose to recover my username
    And I continue the forgot credentials flow
    Then the forgotten username reset screen should be displayed
    And I close the forgotten username reset screen
    Then the login screen should show email and password fields

  @MOB-RR-002
  Scenario: Forgot password by email opens the reset submit screen
    Given the mobile application is launched
    And the Bynfor login screen is displayed
    When I open forgot username or password from login
    Then the forgot credentials chooser should be displayed
    When I choose to recover my password
    And I continue the forgot credentials flow
    Then the forgotten password reset screen should be displayed
    And I close the forgotten username reset screen
    Then the login screen should show email and password fields

  @MOB-RR-003
  Scenario: Forgot password by phone option on reset screen
    Given the mobile application is launched
    And the Bynfor login screen is displayed
    When I open forgot username or password from login
    Then the forgot credentials chooser should be displayed
    When I choose to recover my password
    And I continue the forgot credentials flow
    Then the forgotten password reset screen should be displayed
    And the password reset screen should offer phone delivery
    When I choose phone delivery on the password reset screen
    And I close the forgotten username reset screen
    Then the login screen should show email and password fields