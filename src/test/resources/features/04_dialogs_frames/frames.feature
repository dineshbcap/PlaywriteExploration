# ─────────────────────────────────────────────────────────────────────────────
# Feature: Iframe Interactions
#
# Playwright concepts demonstrated:
#   - page.frameLocator(selector) : scope locators inside an iframe
#   - frameLocator.locator()      : find elements inside the frame
#   - page.frames()               : list all frames including main
#   - frame.evaluate()            : run JS inside a specific frame
#   - frameLocator chaining       : nested frames
#
# frameLocator is preferred over page.frame(name) because:
#   - Supports auto-wait
#   - Works with all Playwright locator APIs
#   - More readable and composable
# ─────────────────────────────────────────────────────────────────────────────
Feature: Iframe Element Interactions
  As a tester
  I want to interact with elements inside iframes
  So that I can test embedded content and third-party widgets

  Background:
    Given I am on the iframe page

  @frames @smoke
  Scenario: Read text content inside an iframe
    # The TinyMCE editor lives inside an <iframe> — we use frameLocator to scope in
    Then the iframe should contain text "Your content goes here."

  @frames
  Scenario: Modify text content inside an iframe
    When I set the iframe text to "Hello from Playwright BDD!"
    Then the iframe should contain text "Hello from Playwright BDD!"

  @frames
  Scenario: Verify the page has iframes
    # page.frames() returns all frames including the main frame
    # A page with one iframe should have 2 frames total (main + iframe)
    Then the page should have more than 1 frames
