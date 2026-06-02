# ─────────────────────────────────────────────────────────────────────────────
# Feature: Login — Basic navigation, fill, click and assertion interactions
#
# Playwright concepts demonstrated:
#   - page.navigate()        : open a URL
#   - locator.fill()         : type into an input field
#   - locator.click()        : click a button
#   - assertThat(locator).isVisible()   : assert element visible
#   - assertThat(page).hasURL(pattern)  : assert page URL
#   - assertThat(locator).containsText(): assert element text
#
# All browsers: Chromium, Firefox, WebKit
# ─────────────────────────────────────────────────────────────────────────────
Feature: Login Page Interactions
  As a user visiting the Herokuapp login page
  I want to test login with valid and invalid credentials
  So that I can verify the authentication flow works correctly

  # ── Background ─────────────────────────────────────────────────────────
  # Background steps run before EVERY scenario in this feature file.
  # Use it for shared preconditions (e.g., navigating to a page).
  Background:
    Given I navigate to the login page

  # ── Scenario 1: Successful login ───────────────────────────────────────
  # Tags: @smoke = should always pass; run with -Dcucumber.tags="@smoke"
  @smoke @login @chromium
  Scenario: Successful login with valid credentials
    # GIVEN — precondition (already in Background)
    When I enter username "tomsmith"
    And I enter password "SuperSecretPassword!"
    And I click the Login button
    # THEN — assertion (auto-retried by Playwright until timeout)
    Then I should see the success message
    And the flash message should contain "You logged into a secure area!"
    And I should be on the secure page

  # ── Scenario 2: Failed login ───────────────────────────────────────────
  @login @negative
  Scenario: Failed login with invalid credentials
    When I enter username "wronguser"
    And I enter password "wrongpass"
    And I click the Login button
    Then I should see the error message
    And the flash message should contain "Your username is invalid!"

  # ── Scenario 3: Login and logout ──────────────────────────────────────
  @login @regression
  Scenario: Login then logout
    When I login with username "tomsmith" and password "SuperSecretPassword!"
    Then I should be on the secure page
    When I click Logout
    Then I should be logged out
    And I navigate to the login page

  # ── Scenario Outline: Data-driven login ───────────────────────────────
  # Scenario Outline runs the same scenario steps with different data rows.
  # <placeholder> in steps are replaced with values from the Examples table.
  @login @data-driven
  Scenario Outline: Login with multiple credential sets
    When I enter username "<username>"
    And I enter password "<password>"
    And I click the Login button
    Then the flash message should contain "<expectedMessage>"

    Examples:
      # Data table: each row is one test run
      | username    | password               | expectedMessage             |
      | tomsmith    | SuperSecretPassword!   | You logged into a secure    |
      | wronguser   | badpass                | Your username is invalid!   |
      | tomsmith    | wrongpass              | Your password is invalid!   |

  # ── Scenario 4: Page title verification ──────────────────────────────
  @smoke @navigation
  Scenario: Verify login page title
    Then the page title should contain "The Internet"

  # ── Scenario 5: Screenshot capture ───────────────────────────────────
  @screenshot
  Scenario: Take a screenshot of the login page
    Then I take a screenshot named "login_page_initial"
