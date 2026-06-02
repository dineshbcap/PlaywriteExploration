package com.playwright.bdd.pages;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.*;
import com.playwright.bdd.config.BrowserManager;
import com.playwright.bdd.config.FrameworkConfig;

import java.nio.file.Paths;

/**
 * BasePage -- abstract base for all Page Object Model (POM) page classes.
 *
 * +------------------------------------------------------------------------------------------------------------------------------------------+
 * |  Page Object Model (POM) Pattern                                    |
 * |                                                                     |
 * |  Each web page / component has one Java class that:                 |
 * |   1. Declares locators (Locator fields)                             |
 * |   2. Exposes actions (click(), fill(), etc.) as meaningful methods  |
 * |   3. Hides raw Playwright API from step definitions                 |
 * |                                                                     |
 * |  Benefits: readable tests, single place to fix a selector change    |
 * +------------------------------------------------------------------------------------------------------------------------------------------+
 *
 * All page classes extend BasePage and call super(page) in their constructor.
 */
public abstract class BasePage {
    private static final Logger log = LoggerFactory.getLogger(BasePage.class);


    // ---- Core Playwright object ----------------------------------------------------------------------------------------

    /**
     * The Playwright Page representing a single browser tab.
     * Every action (click, fill, navigate) goes through this object.
     */
    protected final Page page;

    /**
     * Constructor -- receives the Page from the step definition via DI.
     * The page instance comes from BrowserManager.getPage() via ScenarioContext.
     */
    protected BasePage(Page page) {
        this.page = page;
    }

    // ---- Navigation helpers ----------------------------------------------------------------------------------------------

    /**
     * Navigates to baseUrl + relPath and waits for the page to load.
     *
     * WaitUntilState options:
     *   LOAD          -- fires when the 'load' event fires (DOM + sub-resources)
     *   DOMCONTENTLOADED -- fires when HTML is parsed (faster, no images waited)
     *   NETWORKIDLE   -- waits until no network requests for 500ms (SPAs)
     *   COMMIT        -- fires as soon as the browser commits to the URL
     */
    public void navigateTo(String relPath) {
        String url = FrameworkConfig.getBaseUrl() + relPath;
        log.info("Navigating to: {}", url);
        page.navigate(url, new Page.NavigateOptions().setWaitUntil(WaitUntilState.LOAD));
    }

    /** Navigate to an absolute URL (bypasses baseUrl). */
    public void navigateToAbsolute(String url) {
        log.info("Navigating to absolute URL: {}", url);
        page.navigate(url);
    }

    /** Go back to the previous page in history. */
    public void goBack() {
        page.goBack();
    }

    /** Go forward in browser history. */
    public void goForward() {
        page.goForward();
    }

    /** Reload the current page. */
    public void reload() {
        page.reload();
    }

    // ---- Page info ----------------------------------------------------------------------------------------------------------------

    /** Returns the current page URL. */
    public String getCurrentUrl() {
        return page.url();
    }

    /** Returns the page <title> text. */
    public String getTitle() {
        return page.title();
    }

    // ---- Locator strategies ----------------------------------------------------------------------------------------------
    //
    //  Playwright locators are LAZY -- they don't query the DOM until an
    //  action (click, fill, etc.) is called. This means you can declare
    //  locators in field initializers and they'll always reflect the
    //  current DOM state.
    //
    //  Strategy              Example selector
    //  ------------------------------------------------------------------------------------------------------------------------------------
    //  CSS selector          page.locator("button.submit")
    //  XPath                 page.locator("//button[@type='submit']")
    //  Text content          page.getByText("Sign In")
    //  Role (ARIA)           page.getByRole(AriaRole.BUTTON, opts)
    //  Label (input)         page.getByLabel("Email")
    //  Placeholder           page.getByPlaceholder("Enter email")
    //  Alt text (images)     page.getByAltText("Company logo")
    //  Title attribute       page.getByTitle("Close dialog")
    //  Test ID               page.getByTestId("submit-btn")   (data-testid=)
    //  Nth element           locator.nth(0)  /  locator.first()
    //  Chained               page.locator("form").locator("input")
    //  Filter                locator.filter(new Locator.FilterOptions().setHasText("x"))

    /** Helper: returns a locator for the given CSS/XPath selector. */
    protected Locator find(String selector) {
        return page.locator(selector);
    }

    // ---- Wait helpers ----------------------------------------------------------------------------------------------------------

    /**
     * Waits for an element to be visible in the DOM.
     *
     * Playwright auto-waits for most actions, but explicit waits are useful
     * when you need to assert the state BEFORE performing an action.
     */
    protected void waitForVisible(String selector) {
        page.locator(selector).waitFor(
            new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE)
        );
    }

    /**
     * Waits for an element to be hidden / removed from DOM.
     * Useful when waiting for a loading spinner to disappear.
     */
    protected void waitForHidden(String selector) {
        page.locator(selector).waitFor(
            new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN)
        );
    }

    /**
     * Waits until there are no network requests in flight (for 500ms).
     * Best practice for Single-Page Applications after triggering navigation.
     */
    protected void waitForNetworkIdle() {
        page.waitForLoadState(LoadState.NETWORKIDLE);
    }

    /**
     * Waits for a navigation to complete (page URL or load event).
     * Wrap any action that causes a full-page navigation with this.
     */
    protected void waitForNavigation(Runnable action) {
        page.waitForNavigation(action);
    }

    // ---- Screenshot helper ------------------------------------------------------------------------------------------------

    /**
     * Saves a full-page screenshot to the configured directory.
     *
     * @param name file name (without extension, special chars replaced)
     */
    public void screenshot(String name) {
        String safeName = name.replaceAll("[^a-zA-Z0-9_\\-]", "_");
        String path = FrameworkConfig.getScreenshotDir() + "/" + safeName + ".png";
        page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get(path)).setFullPage(true));
        log.info("Screenshot saved: {}", path);
    }

    // ---- JavaScript execution ------------------------------------------------------------------------------------------

    /**
     * Executes arbitrary JavaScript in the page context.
     *
     * Useful for:
     *  - Scrolling to an element that Playwright can't reach
     *  - Reading computed styles
     *  - Triggering custom events
     *
     * Returns the JS return value as a Java Object.
     */
    public Object executeScript(String script, Object... args) {
        if (args.length == 0) {
            return page.evaluate(script);
        }
        return page.evaluate(script, args[0]);
    }

    /**
     * Scrolls the element matching selector into the visible viewport.
     * Playwright usually handles this automatically, but JS-scroll is a
     * reliable fallback for sticky headers or custom scroll containers.
     */
    protected void scrollIntoView(String selector) {
        page.locator(selector).scrollIntoViewIfNeeded();
    }
}
