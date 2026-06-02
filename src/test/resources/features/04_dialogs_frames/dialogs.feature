# ─────────────────────────────────────────────────────────────────────────────
# Feature: Browser Dialogs — Alert, Confirm, Prompt
#
# Playwright concepts demonstrated:
#   - page.onceDialog(handler) : register a one-shot dialog handler
#   - dialog.accept()          : click OK on any dialog
#   - dialog.dismiss()         : click Cancel on confirm/prompt
#   - dialog.accept(text)      : type into prompt and click OK
#   - dialog.type()            : returns "alert" | "confirm" | "prompt"
#   - dialog.message()         : the text shown in the dialog
#
# IMPORTANT: Register the handler BEFORE triggering the dialog.
# ─────────────────────────────────────────────────────────────────────────────
Feature: Browser Dialog Handling
  As a tester
  I want to handle native browser dialogs
  So that automated tests can interact with alert, confirm, and prompt dialogs

  Background:
    Given I am on the JavaScript alerts page

  # ── Alert dialog ────────────────────────────────────────────────────────
  @dialogs @alert @smoke
  Scenario: Accept a JavaScript alert dialog
    # page.onceDialog fires when alert() is called — we accept it
    When I click the JS Alert button and accept
    Then the alert result should say "You successfully clicked an alert"

  # ── Confirm dialog ──────────────────────────────────────────────────────
  @dialogs @confirm @smoke
  Scenario: Accept a JavaScript confirm dialog
    When I click the JS Confirm button and accept
    Then the confirm result should say "You clicked: Ok"

  @dialogs @confirm
  Scenario: Dismiss a JavaScript confirm dialog
    # dialog.dismiss() = clicking Cancel
    When I click the JS Confirm button and dismiss
    Then the confirm result should say "You clicked: Cancel"

  # ── Prompt dialog ────────────────────────────────────────────────────────
  @dialogs @prompt @smoke
  Scenario: Enter text in a JavaScript prompt dialog
    # dialog.accept(text) = type the text and click OK
    When I click the JS Prompt button and enter "Playwright BDD"
    Then the prompt result should contain "You entered: Playwright BDD"

  @dialogs @prompt
  Scenario: Cancel a JavaScript prompt dialog
    # dialog.dismiss() = clicking Cancel (no text entered)
    When I click the JS Prompt button and cancel
    Then the prompt result should contain "You entered: null"
