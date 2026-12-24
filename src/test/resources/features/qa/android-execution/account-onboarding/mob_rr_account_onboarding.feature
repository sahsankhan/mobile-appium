@qa-android @android @regression @qa-suite-account-onboarding
Feature: Android Execution — Account & Onboarding
  Maps to Android Execution tab, Suite = Account & Onboarding.

  @MOB-RR-001
  Scenario: MOB-RR-001 Signed-in account profile shows username and phone verification fields
    Given I am signed in with the last registered test account
    When I open the Account tab from the bottom navigation
    Then the account profile should show my username
    And the account profile should offer phone identity verification

  @MOB-RR-002
  Scenario: MOB-RR-002 Forgot password by email opens the reset submit screen
    Given the mobile application is launched
    And the Bynfor login screen is displayed
    When I open forgot username or password from login
    And I choose to recover my password
    And I continue the forgot credentials flow
    Then the forgotten password reset screen should be displayed
    And I close the forgotten username reset screen
    Then the login screen should show email and password fields

  @MOB-RR-003
  Scenario: MOB-RR-003 Forgot password by phone option on reset screen
    Given the mobile application is launched
    And the Bynfor login screen is displayed
    When I open forgot username or password from login
    And I choose to recover my password
    And I continue the forgot credentials flow
    Then the forgotten password reset screen should be displayed
    And the password reset screen should offer phone delivery
    When I choose phone delivery on the password reset screen
    And I close the forgotten username reset screen
    Then the login screen should show email and password fields

  @MOB-RR-004
  Scenario: MOB-RR-004 Seller store information form is reachable from the drawer
    Given I am signed in with the last registered test account
    When I open the Bynfor navigation drawer
    And I open seller store information from the drawer
    Then the seller store information form should be displayed

  @MOB-RR-005
  Scenario: MOB-RR-005 First listing prompts store plan before seller listing
    Given I am signed in with the last registered test account
    When I open my listing from the seller drawer
    And I start adding a listing from my listing
    Then a store plan confirmation should be offered for new listings
    And I dismiss the store plan confirmation with cancel

  @MOB-RR-006
  Scenario: MOB-RR-006 Buyer can open a featured product from home catalog
    Given I am signed in with the last registered test account
    When I open a featured product from the home feed
    Then the application should resume without crashing

  @MOB-RR-007
  Scenario: MOB-RR-007 Account shows membership profile metadata
    Given I am signed in with the last registered test account
    When I open the Account tab from the bottom navigation
    Then the account membership profile label should be visible

  @MOB-RR-008
  Scenario: MOB-RR-008 Partnership programs and partner center are reachable
    Given I am signed in with the last registered test account
    When I open partnership programs "Sales Referrals" from the drawer
    Then the application should resume without crashing
    When I open the Partner Center site tab from home
    Then the application should resume without crashing

  @MOB-RR-172
  Scenario: MOB-RR-172 Wallet and membership payment area is reachable
    Given I am signed in with the last registered test account
    When I open the Bynfor navigation drawer
    And I open wallet from the drawer
    Then wallet or payment methods should be visible