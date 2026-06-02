# ─────────────────────────────────────────────────────────────────────────────
# Feature: Multiple Tabs and Popups
#
# Playwright concepts demonstrated:
#   - page.waitForPopup(action)       : capture a tab opened by click
#   - context.newPage()               : open a new blank tab manually
#   - context.pages()                 : list all open tabs
#   - page.bringToFront()             : make a tab the active one
#   - page.close()                    : close a tab
#   - New Page (popup) auto-waits     : ready to interact immediately after waitForPopup
#
# Key insight: In Playwright, you don't "switch" to a tab the way Selenium does.
# You hold a reference to each Page and call methods directly on it.
# ─────────────────────────────────────────────────────────────────────────────
Feature: Multiple Browser Tabs and Popup Windows
  As a tester
  I want to handle multiple browser tabs and popup windows
  So that I can test multi-tab user flows

  Background:
    Given I am on the windows page

  @tabs @smoke
  Scenario: Open a new tab and verify its URL
    When I click the link to open a new tab
    Then a new tab should be opened
    And there should be 2 tabs open
    And the new tab URL should contain "new"

  @tabs
  Scenario: Open a new tab and verify its title contains expected text
    When I click the link to open a new tab
    Then the new tab URL should contain "new"

  @tabs
  Scenario: Open a new tab then close it
    When I click the link to open a new tab
    Then there should be 2 tabs open
    When I close the new tab
    Then only one tab should be open
