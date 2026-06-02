# ─────────────────────────────────────────────────────────────────────────────
# Feature: Mouse and Keyboard Interactions
#
# Playwright concepts demonstrated:
#   - locator.hover()                  : mouseover
#   - locator.dblclick()               : double click
#   - locator.click(MouseButton.RIGHT) : right click / context menu
#   - locator.dragTo(target)           : HTML5 drag and drop (high-level)
#   - page.mouse.move/down/up          : low-level mouse control
#   - page.keyboard.press("Key")       : single key press
#   - page.keyboard.type("text")       : type a string char by char
#   - page.keyboard.press("Control+A") : keyboard shortcuts
#   - locator.focus()                  : programmatic focus
#   - BoundingBox                      : element coordinates for mouse API
# ─────────────────────────────────────────────────────────────────────────────
Feature: Mouse and Keyboard Advanced Interactions
  As a tester
  I want to test complex mouse and keyboard interactions
  So that I can verify interactive UI components

  # ── Hover ─────────────────────────────────────────────────────────────
  @mouse @hover @smoke
  Scenario: Hover over an image to reveal a caption
    Given I am on the hovers page
    When I hover over the image at index 0
    Then the hover caption at index 0 should be visible

  @mouse @hover
  Scenario: Hover over multiple images
    Given I am on the hovers page
    When I hover over the image at index 0
    Then the hover caption at index 0 should be visible
    When I hover over the image at index 1
    Then the hover caption at index 1 should be visible

  # ── Drag and Drop ─────────────────────────────────────────────────────
  @mouse @drag-drop @smoke
  Scenario: Drag column A onto column B
    Given I am on the drag and drop page
    # Initial state: A is on the left, B is on the right
    # After drag: A and B swap positions
    When I drag column A onto column B
    Then column B should display "A"

  # ── Right click ───────────────────────────────────────────────────────
  @mouse @right-click @smoke
  Scenario: Right-click to trigger context menu alert
    Given I am on the context menu page
    # A JS alert fires on right-click — we handle it in the step definition
    When I right click on the context menu area
    Then the URL should contain "context_menu"

  # ── Keyboard interactions ─────────────────────────────────────────────
  @keyboard @smoke
  Scenario: Press the ENTER key and verify result
    Given I am on the key press page
    When I press the "Enter" key
    Then the key press result should show "ENTER"

  @keyboard
  Scenario Outline: Press different keys and verify results
    Given I am on the key press page
    When I press the "<key>" key
    Then the key press result should show "<expectedResult>"

    Examples:
      | key   | expectedResult |
      | a     | A              |
      | Space | SPACE          |
      | Tab   | TAB            |
