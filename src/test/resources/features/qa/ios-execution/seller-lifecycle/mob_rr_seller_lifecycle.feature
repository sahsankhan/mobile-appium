@qa-ios @ios @regression @qa-suite-seller-lifecycle
Feature: iOS Execution — Seller Lifecycle
  Maps to iOS Execution tab, Suite = Seller Lifecycle.
  MOB-RR-021 through MOB-RR-030, plus the next two seller-decision offer cases (032, 038).

  @MOB-RR-021
  Scenario: MOB-RR-021 Simple listing composer opens from My Listing
    Given I am signed in with the last registered test account
    When I open my listing from the seller drawer
    And I start adding a listing from my listing
    Then the simple listing composer should be displayed

  @MOB-RR-022
  Scenario: MOB-RR-022 Detailed listing composer keeps extra fields on List an Item
    Given I am signed in with the last registered test account
    When I open my listing from the seller drawer
    And I start adding a listing from my listing
    Then the detailed listing composer should show additional fields

  @MOB-RR-023
  Scenario: MOB-RR-023 My Listing is the entry point for editing an active listing
    Given I am signed in with the last registered test account
    When I open my listing from the seller drawer
    Then my listings should show the edit entry point

  @MOB-RR-024
  Scenario: MOB-RR-024 Bulk listing import is not the mobile create path
    Given I am signed in with the last registered test account
    When I open my listing from the seller drawer
    Then bulk listing import should stay off the mobile create path

  @MOB-RR-025 @wip
  Scenario: MOB-RR-025 Seller order processing and tracking stay in sync with the buyer
    Given I am signed in with the last registered test account
    Then this seller lifecycle case is not yet automated

  @MOB-RR-026 @wip
  Scenario: MOB-RR-026 Seller invoice matches estimated and final revenue
    Given I am signed in with the last registered test account
    Then this seller lifecycle case is not yet automated

  @MOB-RR-027 @wip
  Scenario: MOB-RR-027 Seller earnings change state only at approved completion
    Given I am signed in with the last registered test account
    Then this seller lifecycle case is not yet automated

  @MOB-RR-028 @wip
  Scenario: MOB-RR-028 Seller payout and withdrawal update wallet history
    Given I am signed in with the last registered test account
    Then this seller lifecycle case is not yet automated

  @MOB-RR-029
  Scenario: MOB-RR-029 My Listing does not keep stale buyer or order checkout state
    Given I am signed in with the last registered test account
    When I open my listing from the seller drawer
    Then my listings should not show stale buyer checkout

  @MOB-RR-030
  Scenario: MOB-RR-030 List an Item does not bypass admin approval for high-value listings
    Given I am signed in with the last registered test account
    When I open my listing from the seller drawer
    And I start adding a listing from my listing
    Then the listing composer should not bypass admin approval

  @MOB-RR-032 @wip
  Scenario: MOB-RR-032 Seller acceptance of a Best Offer creates one payable order
    Given I am signed in with the last registered test account
    Then this seller lifecycle case is not yet automated

  @MOB-RR-038 @wip
  Scenario: MOB-RR-038 Seller accept or reject of a Manual Offer creates at most one order
    Given I am signed in with the last registered test account
    Then this seller lifecycle case is not yet automated
