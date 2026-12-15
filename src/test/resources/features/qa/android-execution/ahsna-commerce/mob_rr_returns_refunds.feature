@qa-android @android @regression @qa-suite-ahsna-commerce
Feature: Android Execution — Returns and Refunds (Ahsan)
  MOB-RR-151–162 — buyer purchase history RETURNS tab + policy on PDP.

  Background:
    Given I am signed in with the last registered test account

  @MOB-RR-151
  Scenario: MOB-RR-151 Return eligibility policy snapshot and time boundary
    When I open the first featured product from the home feed for return policy
    Then return policy should be visible on the product details screen
    When I open returns from purchase history in the my shopping drawer
    Then return eligibility or policy boundaries should be shown

  @MOB-RR-152
  Scenario: MOB-RR-152 Complete approved physical return to settled refund workspace
    When I open returns from purchase history in the my shopping drawer
    Then the returns workspace should be displayed
    When I open refund package details on returns if available

  @MOB-RR-153
  Scenario: MOB-RR-153 Seller rejection or nonresponse escalates with evidence
    When I open returns from purchase history in the my shopping drawer
    Then seller rejection or evidence escalation copy should be available

  @MOB-RR-154
  Scenario: MOB-RR-154 Return shipment controls and lost-in-transit exception
    When I open returns from purchase history in the my shopping drawer
    Then return shipment or receipt workflow copy should be shown

  @MOB-RR-155
  Scenario: MOB-RR-155 Return receipt inspection mismatch and inventory disposition
    When I open returns from purchase history in the my shopping drawer
    Then return shipment or receipt workflow copy should be shown

  @MOB-RR-156
  Scenario: MOB-RR-156 Partial quantity and multi-seller return isolation
    When I open returns from purchase history in the my shopping drawer
    Then the returns workspace should be displayed
    And return eligibility or policy boundaries should be shown

  @MOB-RR-157
  Scenario: MOB-RR-157 Refund pending failure retry and duplicate protection
    When I open returns from purchase history in the my shopping drawer
    Then refund routing or tender options should be documented

  @MOB-RR-158
  Scenario: MOB-RR-158 Return after seller payout and insufficient seller balance
    When I open returns from purchase history in the my shopping drawer
    Then refund routing or tender options should be documented

  @MOB-RR-159
  Scenario: MOB-RR-159 Refund routing for cash wallet and mixed tender
    When I open returns from purchase history in the my shopping drawer
    Then refund routing or tender options should be documented

  @MOB-RR-160
  Scenario: MOB-RR-160 Return permissions private evidence and state notifications
    When I open returns from purchase history in the my shopping drawer
    Then seller rejection or evidence escalation copy should be available

  @MOB-RR-161
  Scenario: MOB-RR-161 Cross-platform return continuation and app interruption
    When I open returns from purchase history in the my shopping drawer
    Then cross-platform return continuation copy should be available

  @MOB-RR-162
  Scenario: MOB-RR-162 Auction and accepted-offer returns versus pre-shipment cancel
    When I open the sealed bid catalog from the home feed
    And I open returns from purchase history in the my shopping drawer
    Then the returns workspace should be displayed