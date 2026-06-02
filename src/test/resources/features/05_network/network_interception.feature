# ─────────────────────────────────────────────────────────────────────────────
# Feature: Network Interception & API Mocking
#
# Playwright concepts demonstrated:
#   - page.route(pattern, handler) : intercept matching HTTP requests
#   - route.fulfill()              : respond with a custom body (mock)
#   - route.abort()                : block the request entirely
#   - route.resume()               : pass through with optional modification
#   - page.onRequest(listener)     : observe all outgoing requests
#   - page.onResponse(listener)    : observe all incoming responses
#   - page.waitForRequest()        : wait for a specific request to be made
#   - page.waitForResponse()       : wait for a specific response
#   - page.unrouteAll()            : remove all route handlers
#
# TAG: @network — activates request logging in CucumberHooks
# ─────────────────────────────────────────────────────────────────────────────
Feature: Network Interception and Mocking
  As a tester
  I want to intercept and mock HTTP requests
  So that I can test UI behaviour with controlled API responses

  # ═══════════════════════════════════════════════════════════════════════
  # Route — block image resources
  # Pattern: page.route("**/*.png", route -> route.abort())
  # ═══════════════════════════════════════════════════════════════════════
  @network @route @smoke
  Scenario: Block all image requests to speed up page load
    Given I block all image requests
    # Navigate after setting up the route — the route applies to all subsequent requests
    When I navigate to "/login"
    Then no request to ".png" should have been made

  # ═══════════════════════════════════════════════════════════════════════
  # Route — mock API response
  # Pattern: page.route("**/api/**", route -> route.fulfill(...))
  # ═══════════════════════════════════════════════════════════════════════
  @network @mock @smoke
  Scenario: Mock an API endpoint to return a custom response
    # Mock set up BEFORE navigation that triggers the API call
    Given I mock the API endpoint "**/api/users" to return status 200 with body "[{\"id\":1,\"name\":\"Test User\"}]"
    When I navigate to "/login"
    # The mock is in place — any request to **/api/users returns our stub
    Then I clear all route handlers

  # ═══════════════════════════════════════════════════════════════════════
  # Route — mock error response
  # Pattern: fulfill with 500 status to test error-handling UI paths
  # ═══════════════════════════════════════════════════════════════════════
  @network @mock
  Scenario: Mock an API endpoint to return a 500 error
    Given I mock the API "**/api/data" to return an error 500
    When I navigate to "/login"
    Then I clear all route handlers

  # ═══════════════════════════════════════════════════════════════════════
  # Request capture — observe all outgoing requests
  # Pattern: page.onRequest() listener + assertion on captured URLs
  # ═══════════════════════════════════════════════════════════════════════
  @network @capture @smoke
  Scenario: Capture and verify all outgoing network requests
    Given I start capturing network requests
    When I navigate to "/login"
    # The login page makes at least one request (the page itself)
    Then at least 1 requests should have been captured

  # ═══════════════════════════════════════════════════════════════════════
  # Wait for specific response
  # Pattern: waitForResponse(url, action) — wraps the triggering action
  # ═══════════════════════════════════════════════════════════════════════
  @network @wait-for-response
  Scenario: Wait for a specific network response during navigation
    # waitForResponse with a URL substring that appears in the page response
    When I navigate to "/login" and wait for a response from "/login"
    Then the URL should contain "login"
