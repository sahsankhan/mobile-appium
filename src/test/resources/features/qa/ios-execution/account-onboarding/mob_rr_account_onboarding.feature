@qa-ios @ios @regression @qa-suite-account-onboarding
Feature: iOS Execution — Account & Onboarding
  Maps to iOS Execution tab, Suite = Account & Onboarding.
  Become Seller / first listing after auth (register, login, logout, forgot) is already covered.

  @MOB-RR-004
  Scenario: MOB-RR-004 Seller store information form is reachable from the drawer
    Given I am signed in with the last registered test account
    When I open the Bynfor navigation drawer
    And I open seller store information from the drawer
    Then the seller store information form should be displayed

  @MOB-RR-005
  Scenario: MOB-RR-005 First listing prompts store plan or list-an-item gate
    Given I am signed in with the last registered test account
    When I open my listing from the seller drawer
    And I start adding a listing from my listing
    Then a store plan confirmation should be offered for new listings
    And I dismiss the store plan confirmation with cancel
