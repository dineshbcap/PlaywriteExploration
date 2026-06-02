package com.playwright.bdd.pages;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.microsoft.playwright.*;

import java.util.List;

/**
 * MultiTabPage -- demonstrates working with MULTIPLE TABS and POPUPS.
 *
 * Target URL: https://the-internet.herokuapp.com/windows
 *             https://the-internet.herokuapp.com/multi_windows
 *
 * Concepts covered:
 *  - context.newPage()             -- open a new tab manually
 *  - page.waitForPopup()           -- capture a tab/window opened by a link click
 *  - context.pages()               -- list all open pages
 *  - Switching between pages       -- page references
 *  - page.bringToFront()           -- make a tab the active one
 *  - page.close()                  -- close a specific tab
 *
 * +------------------------------------------------------------------------------------------------------------------------------------+
 * |  How Playwright handles new windows/tabs                         |
 * |                                                                  |
 * |  When a link opens target="_blank" or JS calls window.open(),    |
 * |  Playwright fires a "popup" event on the parent page.            |
 * |                                                                  |
 * |  Pattern:                                                        |
 * |    Page newTab = page.waitForPopup(() -> link.click());          |
 * |    // newTab is fully ready -- no extra wait needed               |
 * +------------------------------------------------------------------------------------------------------------------------------------+
 */
public class MultiTabPage extends BasePage {
    private static final Logger log = LoggerFactory.getLogger(MultiTabPage.class);


    private final Locator openNewTabLink;   // link that opens a new tab
    private final BrowserContext context;   // needed to open new tabs manually

    public MultiTabPage(Page page) {
        super(page);
        // The "Click Here" link on /windows opens in a new window
        openNewTabLink = page.locator("a[href='/windows/new']");
        // Grab the context so we can inspect all pages in it
        this.context   = page.context();
    }

    // ---- Navigation ----------------------------------------------------------------------------------------------------------------

    public void open() {
        navigateTo("/windows");
    }

    // ---- Opening new tabs ----------------------------------------------------------------------------------------------------

    /**
     * Clicks a link and captures the new tab it opens.
     *
     * waitForPopup() returns the new Page AFTER the popup opens.
     * The lambda is the action that triggers the popup.
     * Playwright automatically waits for the popup to be ready.
     */
    public Page clickLinkAndGetNewTab() {
        log.info("Clicking link -- waiting for new tab/popup");
        Page newTab = page.waitForPopup(() -> openNewTabLink.click());
        log.info("New tab opened: {}", newTab.url());
        return newTab;
    }

    /**
     * Opens a new blank tab within the same BrowserContext.
     * Both tabs share cookies and localStorage (same session).
     */
    public Page openNewTab() {
        Page newTab = context.newPage();
        log.info("New blank tab opened");
        return newTab;
    }

    /**
     * Opens a new tab and navigates it to the given URL.
     */
    public Page openNewTabAt(String url) {
        Page newTab = context.newPage();
        newTab.navigate(url);
        return newTab;
    }

    // ---- Tab management --------------------------------------------------------------------------------------------------------

    /**
     * Returns all open pages (tabs) in the current BrowserContext.
     * context.pages() is ordered by creation time.
     */
    public List<Page> getAllTabs() {
        return context.pages();
    }

    /**
     * Returns the number of open tabs.
     */
    public int getTabCount() {
        return context.pages().size();
    }

    /**
     * Brings the specified tab to the foreground (makes it the active tab).
     * Required before interacting with a non-active tab in headed mode.
     */
    public void switchToTab(Page tab) {
        tab.bringToFront();
        log.info("Switched to tab: {}", tab.url());
    }

    /**
     * Switches to a tab by its zero-based index in the list of open tabs.
     */
    public Page switchToTabByIndex(int index) {
        List<Page> tabs = getAllTabs();
        if (index >= tabs.size()) {
            throw new IndexOutOfBoundsException("Tab index " + index + " out of range, total: " + tabs.size());
        }
        Page tab = tabs.get(index);
        tab.bringToFront();
        log.info("Switched to tab [{}]: {}", index, tab.url());
        return tab;
    }

    /**
     * Closes the given tab.
     * The parent page (the one that opened the popup) is unaffected.
     */
    public void closeTab(Page tab) {
        log.info("Closing tab: {}", tab.url());
        tab.close();
    }

    // ---- Cross-tab data transfer --------------------------------------------------------------------------------------

    /**
     * Reads text from a given Page (not necessarily the current page).
     * This is the key pattern for cross-tab interactions:
     *   1. Get a reference to the other Page
     *   2. Call methods on it directly -- no "switching" needed in code
     */
    public String getTextFromTab(Page tab, String selector) {
        return tab.locator(selector).innerText().trim();
    }

    /**
     * Gets the title of another tab.
     */
    public String getTitleOfTab(Page tab) {
        return tab.title();
    }

    // ---- New BrowserContext (for isolated sessions) ------------------------------------------------

    /**
     * Creates a completely separate BrowserContext for a different user session.
     *
     * Use case: test scenarios where two different users interact simultaneously
     * (e.g., chat application, shared document editing).
     *
     * Note: Contexts don't share cookies or storage -- truly isolated.
     */
    public BrowserContext createIsolatedSession() {
        return context.browser().newContext();
    }
}
