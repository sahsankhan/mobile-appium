@regression @android @ios @sign-in-saved
Feature: Bynfor sign in with last registered account
  Uses config/last-registered-account.properties or test.user.* from register-login.

  Scenario: Log out and sign in again with saved credentials
    Given the mobile application is launched
    And I am signed in with the last registered test account
    When I log out from the Bynfor app
    And I sign in with the last registered test account on the login screen
    Then the Bynfor home screen should be displayed