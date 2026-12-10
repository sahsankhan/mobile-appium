@regression @android @ios
Feature: Bynfor sign in

  Scenario: Invalid credentials keep the user on login
    Given the mobile application is launched
    And the Bynfor login screen is displayed
    When I enter username "invalid@test.example" and password "WrongPass1!"
    And I tap sign in
    Then I should still be on the login screen

  @credentials
  Scenario: Valid configured credentials sign in past login
    Given the mobile application is launched
    And the Bynfor login screen is displayed
    When I sign in with configured test credentials
    Then I should be signed in past the login screen