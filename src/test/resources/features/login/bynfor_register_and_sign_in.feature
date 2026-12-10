@regression @android @register-login @MOB-RR-001 @qa-android @qa-suite-account-onboarding
Feature: Bynfor register then sign in
  Dev build auto-logs in after register (Welcome dialog on home). Sign-in runs only if login is shown again.

  # CAPTCHA is read automatically from captchaView via Tesseract OCR (case-sensitive).

  Scenario: User signs in with credentials from a new registration
    Given the mobile application is launched
    And the Bynfor login screen is displayed
    When I register a new individual Bynfor account
    And I sign in with the registered account credentials
    Then I should be signed in past the login screen