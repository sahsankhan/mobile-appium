@smoke @android @ios @qa-suite-mobile-native @MOB-RR-129
Feature: Application launch
  As a tester
  I want the app to start reliably
  So that automation can run on every build

  Scenario: App launches without crashing
    Given the mobile application is launched
    Then the application should be in a ready state