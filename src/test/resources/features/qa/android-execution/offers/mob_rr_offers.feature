@qa-android @android @regression @qa-suite-offers
Feature: Android Execution — Offers (buyer E2E)
  Maps to Android Execution tab, Suite = Offers (MOB-RR-031–042).
  Buyer-side offer submit, rejection, manage-offers state, and no Stripe checkout.
  Seller accept/counter/pay-timeout cases (032–033, 035, 037–038, 040–041) need a seller fixture — not in this suite.

  Background:
    Given I am signed in with the last registered test account

  @MOB-RR-031
  Scenario: MOB-RR-031 Best Offer below allowed threshold is rejected with no order or payment
    When I open a best offer listing from the home feed
    And I tap make offer on the product details screen
    And I complete age verification if prompted
    And I complete buyer shipping profile if prompted
    And I complete identity verification if prompted
    And I submit a below-threshold offer amount on the make offer form
    Then the offer should be rejected without creating a payable checkout
    When I open bids and offers from the my shopping drawer
    Then manage offers should show the offer as rejected
    And the rejected offer should not be payable from manage offers

  @MOB-RR-034
  Scenario: MOB-RR-034 Rejected offer cannot later be paid or fulfilled
    When I open a best offer listing from the home feed
    And I tap make offer on the product details screen
    And I complete age verification if prompted
    And I complete buyer shipping profile if prompted
    And I submit a below-threshold offer amount on the make offer form
    Then the offer should be rejected without creating a payable checkout
    When I open bids and offers from the my shopping drawer
    Then manage offers should show the offer as rejected
    And the rejected offer should not be payable from manage offers

  @MOB-RR-036
  Scenario: MOB-RR-036 Manual Offer below reserve auto-rejects
    When I open a best offer listing with "Manual" offer type from the home feed
    And I tap make offer on the product details screen
    And I complete age verification if prompted
    And I complete buyer shipping profile if prompted
    And I submit a below-threshold offer amount on the make offer form
    Then the offer should be rejected without creating a payable checkout

  @MOB-RR-039
  Scenario: MOB-RR-039 Automatic Offer below reserve rejects without seller review
    When I open a best offer listing with "Automatic" offer type from the home feed
    And I tap make offer on the product details screen
    And I complete age verification if prompted
    And I complete buyer shipping profile if prompted
    And I submit a below-threshold offer amount on the make offer form
    Then the offer should be rejected without creating a payable checkout

  @MOB-RR-042
  Scenario: MOB-RR-042 Buyer offer history matches manage offers after submission
    When I open a best offer listing from the home feed
    And I tap make offer on the product details screen
    And I complete age verification if prompted
    And I complete buyer shipping profile if prompted
    And I submit a below-threshold offer amount on the make offer form
    Then the offer should be rejected without creating a payable checkout
    When I open bids and offers from the my shopping drawer
    Then manage offers should show the offer as rejected
    And buyer offer history should reflect the recent offer submission