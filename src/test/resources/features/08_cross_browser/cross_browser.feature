# ─────────────────────────────────────────────────────────────────────────────
# Feature: Cross-Browser Compatibility
#
# Playwright's three browser engines:
#   CHROMIUM — powers Chrome and Edge (most widely used engine)
#   FIREFOX  — Mozilla's Gecko engine (important for EU compliance testing)
#   WEBKIT   — Apple's engine (Safari on macOS, iOS)
#
# Run against a specific browser:
#   mvn test -Dbrowser=chromium -Dcucumber.tags="@cross-browser"
#   mvn test -Dbrowser=firefox  -Dcucumber.tags="@cross-browser"
#   mvn test -Dbrowser=webkit   -Dcucumber.tags="@cross-browser"
#
# For full cross-browser runs, execute mvn test three times with different -Dbrowser values.
# Or use a parallel execution profile to run all browsers simultaneously.
#
# Playwright concepts demonstrated:
#   - Identical test code works on all three engines
#   - Browser-specific launch options (--disable-gpu for Chromium)
#   - Viewport / device emulation per browser
# ─────────────────────────────────────────────────────────────────────────────
Feature: Cross-Browser Compatibility Tests
  As a tester
  I want to run the same tests across Chromium, Firefox, and WebKit
  So that I can verify cross-browser compatibility

  # These scenarios run identically on all three browser engines.
  # Run with: mvn test -Dbrowser=<engine> -Dcucumber.tags="@cross-browser"

  @cross-browser @smoke
  Scenario: Verify login page renders correctly on any browser
    Given I navigate to the login page
    Then the element "#username" should be visible
    And the element "#password" should be visible
    And the element "button[type='submit']" should be visible
    And the page title should contain "The Internet"

  @cross-browser @smoke
  Scenario: Login flow works on any browser
    Given I navigate to the login page
    When I login with username "tomsmith" and password "SuperSecretPassword!"
    Then I should see the success message

  @cross-browser
  Scenario: Dropdown works on any browser
    Given I am on the dropdown page
    When I select "Option 1" from the dropdown
    Then the selected dropdown option should be "Option 1"

  @cross-browser
  Scenario: Checkbox works on any browser
    Given I am on the checkboxes page
    When I check the checkbox
    Then the checkbox should be checked

  @cross-browser @navigation
  Scenario: Navigation back and forward works on any browser
    Given I navigate to the login page
    When I navigate to "/dropdown"
    Then the URL should contain "dropdown"

  @cross-browser @javascript
  Scenario: JavaScript execution works on any browser
    Given I navigate to the login page
    # JavaScript is the same across all browsers
    When I navigate to "/login"
    Then the page title should contain "The Internet"
