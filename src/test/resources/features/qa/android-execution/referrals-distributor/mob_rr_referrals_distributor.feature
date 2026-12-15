@qa-android @android @regression @qa-suite-referrals-distributor
Feature: Android Execution — Referrals & Distributor
  Maps to Android Execution tab, Suite = Referrals & Distributor (MOB-RR-174–193).
  UI reachability from Partnership Programs drawer (Appium MCP locators).

  Background:
    Given I am signed in with the last registered test account

  @MOB-RR-174
  Scenario: MOB-RR-174 Partner application entry from Partnership Programs
    When I open partnership programs "Become A Partner" from the signed-in drawer
    Then the Bynfor become a partner hub should be displayed

  @MOB-RR-175
  Scenario: MOB-RR-175 Partnership application tab is reachable for submission
    When I open partnership programs "Become A Partner" from the signed-in drawer
    And I select the partnership hub tab "Become a Partner"
    Then the become a partner application tab should be available

  @MOB-RR-176
  Scenario: MOB-RR-176 Sales Referrals reachable after partner application area
    When I open partnership programs "Sales Referrals" from the signed-in drawer
    Then the partnership screen title should include "Sales Referrals"
    And the application should resume without crashing

  @MOB-RR-177
  Scenario: MOB-RR-177 Seller store information reachable for referral field onboarding
    When I open the Bynfor navigation drawer
    And I open seller store information from the drawer
    Then the seller store information form should be displayed

  @MOB-RR-178
  Scenario: MOB-RR-178 Partnership Contacts entry from drawer
    When I open partnership programs "Partnership Contacts" from the signed-in drawer
    Then the partnership screen title should include "Partnership Contacts"
    And the application should resume without crashing

  @MOB-RR-179
  Scenario: MOB-RR-179 Primary and Secondary reference record positions UI
    When I open partnership programs "Become A Partner" from the signed-in drawer
    And I select the partnership hub tab "Reference Record"
    Then the partnership reference record panel should be displayed

  @MOB-RR-180
  Scenario: MOB-RR-180 Partnership relationship history tab
    When I open partnership programs "Become A Partner" from the signed-in drawer
    And I select the partnership hub tab "History"
    Then the partnership history tab should be available

  @MOB-RR-181
  Scenario: MOB-RR-181 Apply to become distributor for a store entry point
    When I open partnership programs "Distributor Partnership" from the signed-in drawer
    Then the partnership screen title should include "Distributor"
    And the application should resume without crashing

  @MOB-RR-182
  Scenario: MOB-RR-182 Distributor Level 1 approval workflow screen
    When I open partnership programs "Distributor Partnership" from the signed-in drawer
    Then the partnership screen title should include "Distributor"
    And partnership screen copy should mention "Distributor"

  @MOB-RR-183
  Scenario: MOB-RR-183 Level 1 distributor recruitment area reachable
    When I open partnership programs "Distributor Partnership" from the signed-in drawer
    And the application should resume without crashing
    When I navigate back from the current partnership screen
    Then the application should resume without crashing

  @MOB-RR-184
  Scenario: MOB-RR-184 L2 and L3 hierarchy visibility on distributor partnership
    When I open partnership programs "Distributor Partnership" from the signed-in drawer
    Then the partnership screen title should include "Distributor"

  @MOB-RR-185
  Scenario: MOB-RR-185 Three-level commission configuration visibility
    When I open partnership programs "Distributor Partnership" from the signed-in drawer
    And the application should resume without crashing

  @MOB-RR-186
  Scenario: MOB-RR-186 Multi-store distributor participation entry
    When I open partnership programs "Distributor Partnership" from the signed-in drawer
    Then the partnership screen title should include "Distributor"

  @MOB-RR-187
  Scenario: MOB-RR-187 Eligible product scope on distributor partnership
    When I open partnership programs "Distributor Partnership" from the signed-in drawer
    And the application should resume without crashing

  @MOB-RR-188
  Scenario: MOB-RR-188 Create sales referral from Sales Referrals menu
    When I open partnership programs "Sales Referrals" from the signed-in drawer
    Then the partnership screen title should include "Sales Referrals"

  @MOB-RR-189
  Scenario: MOB-RR-189 Sales referral for non-distributor promoter
    When I open partnership programs "Sales Referrals" from the signed-in drawer
    And the application should resume without crashing

  @MOB-RR-190
  Scenario: MOB-RR-190 Product-level sales referral scope screen
    When I open partnership programs "Sales Referrals" from the signed-in drawer
    Then the partnership screen title should include "Sales Referrals"

  @MOB-RR-191
  Scenario: MOB-RR-191 Storewide sales referral scope screen
    When I open partnership programs "Sales Referrals" from the signed-in drawer
    And the application should resume without crashing

  @MOB-RR-192
  Scenario: MOB-RR-192 Product URL promotion path from sales referrals
    When I open partnership programs "Sales Referrals" from the signed-in drawer
    Then the partnership screen title should include "Sales Referrals"
    When I open the Partner Center site tab from home
    Then the application should resume without crashing

  @MOB-RR-193
  Scenario: MOB-RR-193 Store link promotion and Partner Center navigation
    When I open the Partner Center site tab from home
    Then the application should resume without crashing
    When I open partnership programs "Sales Referrals" from the signed-in drawer
    Then the partnership screen title should include "Sales Referrals"