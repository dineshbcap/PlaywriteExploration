# ─────────────────────────────────────────────────────────────────────────────
# Feature: Waits and Assertions — All waiting strategies in Playwright
#
# Playwright concepts demonstrated:
#   - Auto-wait        : built-in before every action
#   - waitFor(VISIBLE) : wait for element to appear
#   - waitFor(HIDDEN)  : wait for element to disappear (spinner)
#   - waitFor(DETACHED): wait for element to be removed from DOM
#   - waitForLoadState : LOAD, DOMCONTENTLOADED, NETWORKIDLE
#   - waitForURL       : wait for URL change (post-navigation)
#   - waitForFunction  : custom JS condition polling
#   - assertThat()     : Playwright's auto-retrying assertions
# ─────────────────────────────────────────────────────────────────────────────
Feature: Wait Strategies and Assertions
  As a tester
  I want to verify all Playwright waiting strategies work correctly
  So that tests are stable and not flaky

  # ═══════════════════════════════════════════════════════════════════════
  # Dynamic Loading — element appears after a delay
  # Pattern: waitFor(HIDDEN) on spinner → waitFor(VISIBLE) on content
  # ═══════════════════════════════════════════════════════════════════════
  @waits @dynamic-loading @smoke @slow
  Scenario: Wait for dynamically loaded element to appear
    Given I am on the dynamic loading page
    # Auto-wait: click() waits for the Start button to be ready
    When I click the Start button and wait for content
    # Explicit wait: content only visible after spinner disappears
    Then the loaded content should be visible
    And the loaded text should say "Hello World!"

  # ═══════════════════════════════════════════════════════════════════════
  # Dynamic Controls — checkbox removed and re-added via AJAX
  # Pattern: waitFor(DETACHED) on removed element → assert gone
  # ═══════════════════════════════════════════════════════════════════════
  @waits @dynamic-controls @slow
  Scenario: Wait for checkbox to be removed from the DOM
    Given I am on the dynamic controls page
    When I remove the checkbox and wait
    Then the wait message should say "It's gone!"

  @waits @dynamic-controls @slow
  Scenario: Wait for input to become enabled
    Given I am on the dynamic controls page
    When I enable the text input
    Then the text input should be enabled
    And the wait message should say "It's enabled!"

  # ═══════════════════════════════════════════════════════════════════════
  # Page-level load state waits
  # ═══════════════════════════════════════════════════════════════════════
  @waits @load-state
  Scenario: Wait for page load state after navigation
    Given I navigate to "/login"
    When I wait for the page to be fully loaded
    Then the page title should contain "The Internet"

  # ═══════════════════════════════════════════════════════════════════════
  # Playwright assertions — assertThat auto-retries
  # assertThat(locator) retries up to the configured timeout
  # ═══════════════════════════════════════════════════════════════════════
  @waits @assertions @smoke
  Scenario: Assert element is visible after navigation
    Given I navigate to the login page
    Then the element "#username" should be visible
    And the element "#password" should be visible
    And the element "button[type='submit']" should be visible

  @waits @assertions
  Scenario: Assert element text content
    Given I navigate to the login page
    Then the element "h2" should contain text "Login Page"

  @waits @assertions
  Scenario: Assert URL after navigation
    Given I navigate to the login page
    Then the URL should contain "login"
