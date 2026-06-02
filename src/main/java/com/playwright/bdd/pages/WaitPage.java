package com.playwright.bdd.pages;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;

import java.util.regex.Pattern;

/**
 * WaitPage -- demonstrates all WAITING strategies in Playwright.
 *
 * Target URL: https://the-internet.herokuapp.com/dynamic_loading
 *             https://the-internet.herokuapp.com/dynamic_controls
 *
 * +------------------------------------------------------------------------------------------------------------------------------------------+
 * |  Playwright Auto-Wait (built-in)                                    |
 * |                                                                     |
 * |  For every action (click, fill, etc.) Playwright AUTOMATICALLY      |
 * |  waits for:                                                         |
 * |    1. Element attached to DOM                                       |
 * |    2. Element visible                                               |
 * |    3. Element stable (no animations)                                |
 * |    4. Element enabled (not disabled)                                |
 * |    5. Pointer events enabled (not obscured)                         |
 * |                                                                     |
 * |  Explicit waits are only needed OUTSIDE of actions -- e.g. when     |
 * |  you need to assert a state BEFORE triggering the next action.      |
 * +------------------------------------------------------------------------------------------------------------------------------------------+
 *
 * Concepts covered:
 *  - Auto-wait (built-in)
 *  - waitFor(state)    -- wait for element visibility state
 *  - waitForLoadState  -- DOM, load, networkidle
 *  - waitForURL        -- wait for URL to match pattern
 *  - waitForFunction   -- custom JS condition
 *  - waitForSelector   -- legacy API (prefer waitFor on Locator)
 *  - expect().toBeVisible() -- assertion-based waiting (recommended)
 */
public class WaitPage extends BasePage {
    private static final Logger log = LoggerFactory.getLogger(WaitPage.class);


    // Dynamic loading page locators
    private final Locator startButton;      // Start loading
    private final Locator loadingSpinner;   // Shows during load
    private final Locator loadedContent;    // Hidden until fully loaded

    // Dynamic controls page locators
    private final Locator removeAddButton;
    private final Locator enableDisableButton;
    private final Locator checkbox;
    private final Locator textInput;
    private final Locator waitMessage;      // "It's gone!" or "It's back!"

    public WaitPage(Page page) {
        super(page);

        // Dynamic loading
        startButton    = page.locator("button");
        loadingSpinner = page.locator("#loading");
        loadedContent  = page.locator("#finish h4");

        // Dynamic controls -- first() avoids strict mode error when multiple buttons match
        removeAddButton    = page.locator("#checkbox-example button");
        enableDisableButton= page.locator("#input-example button");
        checkbox           = page.locator("#checkbox");
        textInput          = page.locator("input[type='text']");
        waitMessage        = page.locator("#message");
    }

    // ---- Navigation ----------------------------------------------------------------------------------------------------------------

    public void openDynamicLoadingPage() {
        navigateTo("/dynamic_loading/1"); // element hidden until loaded
    }

    public void openDynamicControlsPage() {
        navigateTo("/dynamic_controls");
    }

    // ---- Strategy 1: Playwright Auto-Wait ------------------------------------------------------------------

    /**
     * Playwright's auto-wait is the most important concept.
     *
     * When you call startButton.click(), Playwright automatically waits
     * until the button is ready to be clicked. No Thread.sleep() needed.
     *
     * After clicking Start, we wait for the loaded content to appear --
     * this is an EXPLICIT WAIT because we're asserting state, not acting.
     */
    public void clickStartAndWait() {
        log.info("Clicking Start -- Playwright auto-waits for button to be ready");
        startButton.click(); // auto-wait: ensures button is visible + enabled

        // Explicit wait: wait for loading spinner to disappear
        waitForSpinnerToDisappear();

        // Explicit wait: wait for content to appear
        waitForLoadedContent();
    }

    // ---- Strategy 2: waitFor() on a Locator --------------------------------------------------------------

    /**
     * Waits for the loading spinner to become HIDDEN.
     *
     * WaitForSelectorState options:
     *   ATTACHED  -- element exists in DOM (may be invisible)
     *   DETACHED  -- element removed from DOM
     *   VISIBLE   -- element is visible (non-zero size, not display:none)
     *   HIDDEN    -- element is invisible (hidden, display:none, or absent)
     */
    public void waitForSpinnerToDisappear() {
        log.info("Waiting for spinner to hide");
        loadingSpinner.waitFor(
            new Locator.WaitForOptions()
                .setState(WaitForSelectorState.HIDDEN)
                .setTimeout(15000) // override default timeout for this wait
        );
    }

    /**
     * Waits for the finish content to become VISIBLE.
     */
    public void waitForLoadedContent() {
        log.info("Waiting for loaded content to appear");
        loadedContent.waitFor(
            new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE)
        );
    }

    /** Returns the text of the loaded content element. */
    public String getLoadedText() {
        return loadedContent.innerText().trim();
    }

    // ---- Strategy 3: waitForLoadState --------------------------------------------------------------------------

    /**
     * Waits for the page-level load state.
     *
     * LoadState values:
     *   LOAD            -- 'load' event fired (DOM + sub-resources ready)
     *   DOMCONTENTLOADED-- DOM parsed, scripts not necessarily run
     *   NETWORKIDLE     -- no new requests for 500ms (good for SPAs)
     *
     * Best practice: use NETWORKIDLE after SPA navigation (React, Angular, Vue).
     */
    public void waitForPageFullyLoaded() {
        page.waitForLoadState(LoadState.LOAD);
        log.info("Page 'load' event fired");
    }

    public void waitForNetworkIdle() {
        page.waitForLoadState(LoadState.NETWORKIDLE);
        log.info("Network idle");
    }

    // ---- Strategy 4: waitForURL ----------------------------------------------------------------------------------------

    /**
     * Waits for the page URL to match a string, glob pattern, or regex.
     *
     * Use after: login redirects, form submissions, SPA route changes.
     *
     * Pattern forms (note: use &#47; for / inside Javadoc to avoid comment termination):
     *   String:  exact URL string
     *   Glob:    "**&#47;dashboard" - glob pattern with wildcard
     *   Regex:   Pattern.compile(".*dashboard.*") - regular expression
     */
    public void waitForUrlContaining(String urlSubstring) {
        log.info("Waiting for URL to contain: {}", urlSubstring);
        page.waitForURL("**" + urlSubstring + "**");
    }

    public void waitForUrlMatchingPattern(Pattern pattern) {
        page.waitForURL(pattern);
    }

    // ---- Strategy 5: waitForFunction ------------------------------------------------------------------------------

    /**
     * Waits until a custom JavaScript expression returns a truthy value.
     *
     * Use for:
     *  - Waiting for a global JS variable to be set (e.g., window.appReady = true)
     *  - Waiting for a computed style to reach a specific value
     *  - Any condition not expressible with other waitFor methods
     *
     * The JS expression is evaluated in the browser context repeatedly until true.
     */
    public void waitForJsCondition(String jsExpression) {
        log.info("Waiting for JS condition: {}", jsExpression);
        page.waitForFunction(jsExpression);
    }

    /**
     * Waits for a specific element count using waitForFunction.
     */
    public void waitForElementCount(String selector, int expectedCount) {
        page.waitForFunction(
            "([sel, count]) => document.querySelectorAll(sel).length === count",
            new Object[]{selector, expectedCount}
        );
    }

    // ---- Strategy 6: Dynamic controls --------------------------------------------------------------------------

    /**
     * Removes the checkbox and waits for the success message.
     *
     * This tests waiting for an element to disappear AND for a confirmation
     * message to appear -- common pattern for delete/remove operations.
     */
    public void removeCheckbox() {
        removeAddButton.click();
        // Checkbox is being removed via AJAX -- wait for it to disappear
        checkbox.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED));
        // Wait for "It's gone!" message
        waitMessage.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
    }

    /**
     * Enables the text input (previously disabled) and waits.
     *
     * isEnabled() / isDisabled() -- check element's enabled state.
     * After clicking Enable, wait for the input to become enabled.
     */
    public void enableTextInput() {
        enableDisableButton.click();
        // Wait for the input to become enabled (Playwright waits automatically for most actions
        // but for isEnabled() assertion we need an explicit wait)
        textInput.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        // Use waitForFunction to poll isEnabled state
        page.waitForFunction(
            "() => !document.querySelector('input[type=text]').disabled"
        );
    }

    /** Returns true if the text input is currently enabled. */
    public boolean isTextInputEnabled() {
        return textInput.isEnabled();
    }

    /** Returns the message shown after dynamic control changes. */
    public String getWaitMessage() {
        return waitMessage.innerText().trim();
    }

    // ---- Hard wait (anti-pattern reference) --------------------------------------------------------------

    /**
     * DO NOT USE in real tests -- shown here as an anti-pattern example.
     *
     * Thread.sleep() is fragile: it either waits too long (slow tests)
     * or not long enough (flaky tests on slow CI).
     *
     * Always prefer waitFor, waitForLoadState, or waitForFunction instead.
     *
     * @deprecated Use explicit Playwright waits instead
     */
    @Deprecated(forRemoval = false)
    public void hardWait(long milliseconds) {
        try {
            log.warn("ANTI-PATTERN: using Thread.sleep({}) -- replace with Playwright waits", milliseconds);
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
