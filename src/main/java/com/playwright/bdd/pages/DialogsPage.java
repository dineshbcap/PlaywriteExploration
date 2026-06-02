package com.playwright.bdd.pages;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.microsoft.playwright.*;

/**
 * DialogsPage -- demonstrates handling of BROWSER DIALOGS.
 *
 * Target URL: https://the-internet.herokuapp.com/javascript_alerts
 *
 * Concepts covered:
 *  - Alert dialog   -- user must click OK
 *  - Confirm dialog -- user clicks OK or Cancel
 *  - Prompt dialog  -- user types text then clicks OK/Cancel
 *  - page.onDialog() -- Playwright's dialog event handler
 *
 * +----------------------------------------------------------------------------------------------------------------------------------+
 * |  IMPORTANT: Playwright dialogs                                  |
 * |                                                                 |
 * |  Native JS dialogs (alert/confirm/prompt) are auto-dismissed    |
 * |  with ACCEPT by default if no handler is registered.           |
 * |                                                                 |
 * |  To handle them: register page.onDialog() BEFORE the action    |
 * |  that triggers the dialog. The handler runs synchronously on    |
 * |  the Playwright thread when the dialog appears.                 |
 * +----------------------------------------------------------------------------------------------------------------------------------+
 */
public class DialogsPage extends BasePage {
    private static final Logger log = LoggerFactory.getLogger(DialogsPage.class);


    // ---- Locators --------------------------------------------------------------------------------------------------------------------

    private final Locator alertButton;     // triggers window.alert()
    private final Locator confirmButton;   // triggers window.confirm()
    private final Locator promptButton;    // triggers window.prompt()
    private final Locator resultText;      // shows result of the dialog action

    // Storage for the captured dialog message and last handler outcome
    private String lastDialogMessage = "";

    public DialogsPage(Page page) {
        super(page);

        alertButton   = page.locator("button[onclick='jsAlert()']");
        confirmButton = page.locator("button[onclick='jsConfirm()']");
        promptButton  = page.locator("button[onclick='jsPrompt()']");
        resultText    = page.locator("#result");
    }

    // ---- Navigation ----------------------------------------------------------------------------------------------------------------

    public void open() {
        navigateTo("/javascript_alerts");
    }

    // ---- Alert dialog ------------------------------------------------------------------------------------------------------------

    /**
     * Clicks the Alert button and accepts (OK) the dialog.
     *
     * page.onDialog() is event-driven:
     *  1. Register the handler (accept/dismiss/fill)
     *  2. Trigger the action that causes the dialog
     *  3. Playwright fires the handler when the dialog appears
     *  4. Remove the handler after use (one-shot: use onceDialog)
     */
    public void clickAlertAndAccept() {
        log.info("Clicking Alert button -- will accept dialog");

        // Register one-shot dialog handler: accept the alert
        page.onceDialog(dialog -> {
            log.info("Dialog type: {} | message: {}", dialog.type(), dialog.message());
            lastDialogMessage = dialog.message();
            dialog.accept(); // Click OK
        });

        alertButton.click();
    }

    // ---- Confirm dialog --------------------------------------------------------------------------------------------------------

    /**
     * Clicks the Confirm button and accepts the dialog (clicks OK).
     *
     * dialog.type() returns: "alert" | "confirm" | "prompt" | "beforeunload"
     */
    public void clickConfirmAndAccept() {
        log.info("Clicking Confirm button -- will accept (OK)");

        page.onceDialog(dialog -> {
            lastDialogMessage = dialog.message();
            dialog.accept(); // Press OK on the confirm dialog
        });

        confirmButton.click();
    }

    /**
     * Clicks the Confirm button and dismisses the dialog (clicks Cancel).
     */
    public void clickConfirmAndDismiss() {
        log.info("Clicking Confirm button -- will dismiss (Cancel)");

        page.onceDialog(dialog -> {
            lastDialogMessage = dialog.message();
            dialog.dismiss(); // Press Cancel on the confirm dialog
        });

        confirmButton.click();
    }

    // ---- Prompt dialog ----------------------------------------------------------------------------------------------------------

    /**
     * Clicks the Prompt button, types the given text, and accepts.
     *
     * dialog.accept(text) fills the prompt input AND clicks OK.
     * dialog.dismiss() cancels without entering text.
     */
    public void clickPromptAndEnterText(String text) {
        log.info("Clicking Prompt button -- will enter: {}", text);

        page.onceDialog(dialog -> {
            lastDialogMessage = dialog.message();
            dialog.accept(text); // Type into prompt and click OK
        });

        promptButton.click();
    }

    /**
     * Clicks the Prompt button and dismisses (Cancel) without entering text.
     */
    public void clickPromptAndDismiss() {
        page.onceDialog(dialog -> {
            lastDialogMessage = dialog.message();
            dialog.dismiss();
        });

        promptButton.click();
    }

    // ---- State queries ----------------------------------------------------------------------------------------------------------

    /** Returns the result text shown on the page after dialog interaction. */
    public String getResultText() {
        return resultText.innerText().trim();
    }

    /** Returns the message text from the last dialog that appeared. */
    public String getLastDialogMessage() {
        return lastDialogMessage;
    }

    // ---- Page beforeunload dialog ------------------------------------------------------------------------------------

    /**
     * Sets up a handler for the 'beforeunload' dialog.
     *
     * beforeunload fires when the user navigates away from a page that
     * has unsaved changes. It shows a "Are you sure you want to leave?" dialog.
     *
     * Note: Playwright accepts beforeunload by default (navigates away).
     * To cancel navigation: dialog.dismiss() inside the handler.
     */
    public void handleBeforeUnloadAccept() {
        page.onceDialog(dialog -> {
            if ("beforeunload".equals(dialog.type())) {
                log.info("Handling beforeunload dialog -- accepting");
                dialog.accept();
            }
        });
    }
}
