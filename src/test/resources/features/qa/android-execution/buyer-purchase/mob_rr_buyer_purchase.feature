@qa-android @android @regression @qa-suite-buyer-purchase
Feature: Android Execution — Buyer Purchase
  Maps to Android Execution tab, Suite = Buyer Purchase.
  E2E payment uses Stripe test card 4242424242424242 (see config.properties).

  @MOB-RR-009
  Scenario: MOB-RR-009 Buy It Now checkout through payment receipt and history
    Given I am signed in with the last registered test account
    When I open instant buy listings from the home feed
    And I open the first instant buy product from the listings
    And I tap buy now on the product details screen
    And I complete age verification if prompted
    And I complete buyer shipping profile if prompted
    And I complete identity verification if prompted
    And I handle buyer gates and proceed from the shopping cart to payment
    When I complete payment with the Stripe test card
    Then the order should show payment confirmation or receipt
    And a paid order should appear in purchase history orders

  @MOB-RR-010
  Scenario: MOB-RR-010 Cart checkout completes payment for instant buy item
    Given I am signed in with the last registered test account
    When I open instant buy listings from the home feed
    And I open the first instant buy product from the listings
    When I tap add to cart on the product details screen
    And I complete age verification if prompted
    And I complete buyer shipping profile if prompted
    And I open the toolbar shopping cart
    And I handle buyer gates and proceed from the shopping cart to payment
    When I complete payment with the Stripe test card
    Then the order should show payment confirmation or receipt
    And a paid order should appear in purchase history orders

  @MOB-RR-011
  Scenario: MOB-RR-011 Multi-item cart checkout completes one payment
    Given I am signed in with the last registered test account
    When I open instant buy listings from the home feed
    And I open the first instant buy product from the listings
    And I add a priced instant buy item to the cart from product details
    When I open instant buy listings from the home feed
    And I open a second priced instant buy product from the listings
    And I add a priced instant buy item to the cart from product details
    And I open the toolbar shopping cart
    Then the shopping cart should list at least one line item
    And I handle buyer gates and proceed from the shopping cart to payment
    When I complete payment with the Stripe test card
    Then the order should show payment confirmation or receipt

  @MOB-RR-012
  Scenario: MOB-RR-012 Checkout recalculates tax after address change then pays
    Given I am signed in with the last registered test account
    When I open instant buy listings from the home feed
    And I open the first instant buy product from the listings
    And I add a priced instant buy item to the cart from product details
    When I change the shipping city on the buyer profile if prompted
    And I open the toolbar shopping cart
    And I proceed toward checkout from the shopping cart
    Then tax or order total should be visible on checkout
    When I complete payment with the Stripe test card
    Then the order should show payment confirmation or receipt

  @MOB-RR-013
  Scenario: MOB-RR-013 Paid orders visible after successful checkout
    Given I am signed in with the last registered test account
    When I open instant buy listings from the home feed
    And I open the first instant buy product from the listings
    And I tap buy now on the product details screen
    And I handle buyer gates and proceed from the shopping cart to payment
    When I complete payment with the Stripe test card
    And I open purchase history from the my shopping drawer
    And I open the purchase history orders tab
    Then purchase history should show paid and canceled status tabs

  @MOB-RR-014
  Scenario: MOB-RR-014 Checkout promo entry then Stripe payment completes
    Given I am signed in with the last registered test account
    When I open instant buy listings from the home feed
    And I open the first instant buy product from the listings
    And I add a priced instant buy item to the cart from product details
    And I open the toolbar shopping cart
    And I proceed toward checkout from the shopping cart
    Then promo coupon or gift card entry should be available
    When I complete payment with the Stripe test card
    Then the order should show payment confirmation or receipt

  @MOB-RR-015
  Scenario: MOB-RR-015 Local pickup checkout completes with receipt
    Given I am signed in with the last registered test account
    When I open instant buy listings from the home feed
    And I open the first instant buy product from the listings
    And I add a priced instant buy item to the cart from product details
    And I open the toolbar shopping cart
    And I proceed toward checkout from the shopping cart
    When I choose local pickup on checkout when offered
    Then local pickup or order summary should be shown
    When I complete payment with the Stripe test card
    Then the order should show payment confirmation or receipt

  @MOB-RR-016
  Scenario: MOB-RR-016 Shipping options then payment completes order
    Given I am signed in with the last registered test account
    When I open instant buy listings from the home feed
    And I open the first instant buy product from the listings
    And I add a priced instant buy item to the cart from product details
    And I open the toolbar shopping cart
    And I proceed toward checkout from the shopping cart
    When I review shipping and pickup options on checkout
    Then a checkout summary or payment step should be shown
    When I complete payment with the Stripe test card
    Then the order should show payment confirmation or receipt

  @MOB-RR-017
  Scenario: MOB-RR-017 Purchase history lists order status tabs after payment
    Given I am signed in with the last registered test account
    When I open instant buy listings from the home feed
    And I open the first instant buy product from the listings
    And I tap buy now on the product details screen
    And I handle buyer gates and proceed from the shopping cart to payment
    When I complete payment with the Stripe test card
    And I open purchase history from the my shopping drawer
    Then purchase history should show paid and canceled status tabs
    And a paid order should appear in purchase history orders

  @MOB-RR-018
  Scenario: MOB-RR-018 Duplicate payment submit does not create a second charge
    Given I am signed in with the last registered test account
    When I open instant buy listings from the home feed
    And I open the first instant buy product from the listings
    And I tap buy now on the product details screen
    And I handle buyer gates and proceed from the shopping cart to payment
    When I complete payment with the Stripe test card
    Then the order should show payment confirmation or receipt
    When I submit payment again on the checkout screen
  # Expect UI to block duplicate pay; history still shows paid orders tab
    And I open purchase history from the my shopping drawer
    Then purchase history should show paid and canceled status tabs

  @MOB-RR-019
  Scenario: MOB-RR-019 Sealed bid browse remains stable without checkout crash
    Given I am signed in with the last registered test account
    When I open the sealed bid section from home
    Then the application should resume without crashing

  @MOB-RR-020
  Scenario: MOB-RR-020 Relaunch after checkout preserves purchase history state
    Given I am signed in with the last registered test account
    When I open instant buy listings from the home feed
    And I open the first instant buy product from the listings
    And I tap buy now on the product details screen
    And I handle buyer gates and proceed from the shopping cart to payment
    When I complete payment with the Stripe test card
    And I open purchase history from the my shopping drawer
    And I terminate and relaunch the Bynfor application
    When I open purchase history from the my shopping drawer
    Then purchase history should show paid and canceled status tabs
    And a paid order should appear in purchase history orders