@qa-android @android @regression @qa-suite-ahsna-commerce
Feature: Android Execution — Auction-linked Rewards (Ahsan, excludes Bobby MOB-RR-085–089)
  MOB-RR-090–095 — sealed bid detail + Wallet + Moments surfaces.

  Background:
    Given I am signed in with the last registered test account

  @MOB-RR-090
  Scenario: MOB-RR-090 Reward fee and restricted release effective rule
    When I open the sealed bid catalog from the home feed
    And I open the first sealed bid listing from the catalog
    And I tap bid now on the auction details screen
    Then auction skill reward entry should be visible on auction details
    And reward fee or release rules should be documented

  @MOB-RR-091
  Scenario: MOB-RR-091 Canceled or refunded reward pending and released amounts
    When I open wallet from the signed-in navigation drawer
    Then canceled or refunded reward handling copy should be shown

  @MOB-RR-092
  Scenario: MOB-RR-092 Sharing thresholds and Foundation deadline
    When I open the sealed bid catalog from the home feed
    And I open the first sealed bid listing from the catalog
    And I tap bid now on the auction details screen
    Then sharing thresholds or Foundation deadline copy should be shown

  @MOB-RR-093
  Scenario: MOB-RR-093 Weekend qualification and Join use approved transaction cutoff
    When I open wallet from the signed-in navigation drawer
    Then weekend party eligibility or join cutoff copy should be shown

  @MOB-RR-094
  Scenario: MOB-RR-094 Weekend caps and unclaimed fund reconcile to Foundation
    When I open wallet from the signed-in navigation drawer
    Then sharing thresholds or Foundation deadline copy should be shown

  @MOB-RR-095
  Scenario: MOB-RR-095 Daily party eligibility schedule and funding via Moments
    When I open the Moments tab for daily party rewards
    Then the daily party or Moments reward surface should be shown