# ─────────────────────────────────────────────────────────────────────────────
# Feature: Form Interactions — Dropdown, Checkbox, Number Input, File Upload
#
# Playwright concepts demonstrated:
#   - selectOption(label/value/index)   : dropdown selection
#   - check() / uncheck()               : checkbox interaction
#   - isChecked()                       : read checkbox state
#   - fill()                            : type in number field
#   - press("ArrowUp/Down")             : keyboard increment/decrement
#   - setInputFiles()                   : file upload (no dialog needed)
#   - allInnerTexts()                   : read all option texts
#   - inputValue()                      : read form field value
# ─────────────────────────────────────────────────────────────────────────────
Feature: Form Element Interactions
  As a tester
  I want to interact with all types of HTML form elements
  So that I can verify form functionality

  # ═══════════════════════════════════════════════════════════════════════
  # DROPDOWN / SELECT
  # ═══════════════════════════════════════════════════════════════════════
  @forms @dropdown @smoke
  Scenario: Select dropdown option by visible text
    Given I am on the dropdown page
    When I select "Option 1" from the dropdown
    Then the selected dropdown option should be "Option 1"

  @forms @dropdown
  Scenario: Select dropdown option by index
    Given I am on the dropdown page
    When I select dropdown option at index 1
    Then the selected dropdown option should be "Option 1"

  @forms @dropdown
  Scenario: Select dropdown option by value attribute
    Given I am on the dropdown page
    When I select dropdown option by value "2"
    Then the selected dropdown option should be "Option 2"

  @forms @dropdown
  Scenario: Verify all dropdown options are present
    Given I am on the dropdown page
    Then the dropdown should have 3 options

  # ═══════════════════════════════════════════════════════════════════════
  # CHECKBOXES
  # ═══════════════════════════════════════════════════════════════════════
  @forms @checkbox @smoke
  Scenario: Check a checkbox
    Given I am on the checkboxes page
    When I check the checkbox
    Then the checkbox should be checked

  @forms @checkbox
  Scenario: Uncheck a checkbox
    Given I am on the checkboxes page
    # The first checkbox on /checkboxes is initially unchecked
    When I check the checkbox
    And I uncheck the checkbox
    Then the checkbox should be unchecked

  # ═══════════════════════════════════════════════════════════════════════
  # NUMBER INPUT — keyboard interactions
  # ═══════════════════════════════════════════════════════════════════════
  @forms @number-input
  Scenario: Fill a number input with a value
    Given I am on the number input page
    When I type "42" in the number input
    Then the number input should show "42"

  @forms @number-input
  Scenario: Increment number input using arrow keys
    Given I am on the number input page
    When I type "5" in the number input
    And I increment the number input 3 times
    Then the number input should show "8"

  @forms @number-input
  Scenario: Decrement number input below initial value
    Given I am on the number input page
    When I type "10" in the number input
    And I decrement the number input 4 times
    Then the number input should show "6"

  # ═══════════════════════════════════════════════════════════════════════
  # FILE UPLOAD — setInputFiles (no native dialog)
  # ═══════════════════════════════════════════════════════════════════════
  @forms @file-upload
  Scenario: Upload a single file
    Given I am on the file upload page
    # The file path is relative to the project root — create a test file first
    When I upload the file "src/test/resources/testdata/sample.txt"
    And I submit the file upload
    Then the uploaded file name should be "sample.txt"
