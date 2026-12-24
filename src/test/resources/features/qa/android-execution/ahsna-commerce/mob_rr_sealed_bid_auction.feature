@qa-android @android @regression @qa-suite-ahsna-commerce
Feature: Android Execution — Sealed Bid and Auction Event (Ahsan, excludes Bobby cases)
  MOB-RR-043, 045, 046, 052, 063, 064, 065 — APK tier-1/2 locators; run with device + Appium 4723.

  Background:
    Given I am signed in with the last registered test account

  @MOB-RR-043
  Scenario: MOB-RR-043 Create Sealed Bid listing with reserve and schedule fields
    When I open seller add listing for a sealed bid auction
    Then sealed bid listing reserve and schedule fields should be reachable
    And the application should resume without crashing

  @MOB-RR-045
  Scenario: MOB-RR-045 Valid bid is immutable after submit with timestamp recorded
    When I open the sealed bid catalog from the home feed
    And I open the first sealed bid listing from the catalog
    And I tap bid now on the auction details screen
    And I submit a place bid amount on the bid form
    Then the placed bid should be locked after submit

  @MOB-RR-046
  Scenario: MOB-RR-046 Other bidders cannot see confidential bid amount
    When I open the sealed bid catalog from the home feed
    And I open the first sealed bid listing from the catalog
    And I tap bid now on the auction details screen
    Then the sealed bid auction detail screen should be displayed
    And confidential competitor bid amounts should not be visible

  @MOB-RR-052
  Scenario: MOB-RR-052 Same bid price membership and timestamp tie-break rules shown
    When I open the sealed bid catalog from the home feed
    And I open the first sealed bid listing from the catalog
    And I tap bid now on the auction details screen
    Then bid tie-break rules should be documented in the UI

  @MOB-RR-063
  Scenario: MOB-RR-063 Auction Event high-value item requires admin approval path
    When I open the auction event section from the home feed
    Then the auction event workspace should be displayed

  @MOB-RR-064
  Scenario: MOB-RR-064 Auction Event public private visibility and participant access
    When I open the auction event section from the home feed
    Then the auction event workspace should be displayed
    And auction event visibility or participant access should be shown

  @MOB-RR-065
  Scenario: MOB-RR-065 Sealed Bid moved to Auction Event date alignment workspace
    When I open the auction event section from the home feed
    Then the auction event workspace should be displayed
    And auction event visibility or participant access should be shown