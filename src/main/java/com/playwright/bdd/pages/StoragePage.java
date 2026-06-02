package com.playwright.bdd.pages;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.Cookie;
import com.playwright.bdd.config.FrameworkConfig;

import java.nio.file.Paths;
import java.util.List;

/**
 * StoragePage -- demonstrates BROWSER STORAGE interactions.
 *
 * Concepts covered:
 *  - Cookies    -- add, get, delete, clear
 *  - localStorage  -- setItem, getItem, removeItem, clear
 *  - sessionStorage -- same API as localStorage but session-scoped
 *  - context.storageState() -- export entire session (cookies + storage) to JSON
 *  - context.addCookies()   -- inject cookies (pre-authenticate tests)
 *
 * +----------------------------------------------------------------------------------------------------------------------------------------+
 * |  Storage types compared                                            |
 * |                                                                    |
 * |  Cookies       -- sent with every HTTP request, domain-scoped,      |
 * |                  can be HttpOnly (no JS), expires                  |
 * |  localStorage  -- persists after browser close, origin-scoped,     |
 * |                  ~5MB, accessible from JS only                     |
 * |  sessionStorage-- same as localStorage but cleared on tab close    |
 * +----------------------------------------------------------------------------------------------------------------------------------------+
 */
public class StoragePage extends BasePage {
    private static final Logger log = LoggerFactory.getLogger(StoragePage.class);


    private final BrowserContext context;

    public StoragePage(Page page) {
        super(page);
        this.context = page.context();
    }

    // ---- Navigation ----------------------------------------------------------------------------------------------------------------

    public void open() {
        navigateTo("/");
    }

    // ---- Cookies ----------------------------------------------------------------------------------------------------------------------

    /**
     * Returns all cookies for the current context (all domains).
     * Each cookie is a Map with: name, value, domain, path, expires, etc.
     */
    public List<Cookie> getAllCookies() {
        List<Cookie> cookies = context.cookies();
        log.info("Total cookies: {}", cookies.size());
        return cookies;
    }

    /**
     * Returns cookies filtered to the current page's URL.
     */
    public List<Cookie> getCookiesForCurrentPage() {
        return context.cookies(page.url());
    }

    /**
     * Gets the value of a specific cookie by name.
     * Returns null if the cookie doesn't exist.
     */
    public String getCookieValue(String name) {
        return context.cookies().stream()
            .filter(c -> c.name.equals(name))
            .map(c -> c.value)
            .findFirst()
            .orElse(null);
    }

    /**
     * Adds / sets a cookie in the browser context.
     *
     * AddCookies fields:
     *   name    -- cookie name (required)
     *   value   -- cookie value (required)
     *   url     -- OR domain+path (one is required)
     *   domain  -- cookie domain
     *   path    -- cookie path (default "/")
     *   expires -- Unix timestamp; -1 = session cookie
     *   httpOnly -- true = not accessible from JS
     *   secure  -- true = HTTPS only
     *   sameSite -- "Strict" | "Lax" | "None"
     */
    public void setCookie(String name, String value) {
        // Cookie is com.microsoft.playwright.options.Cookie with public fields
        Cookie cookie = new Cookie(name, value);
        cookie.url = page.url();
        context.addCookies(List.of(cookie));
        log.info("Cookie set: {}={}", name, value);
    }

    /**
     * Adds an authentication cookie to bypass the login form entirely.
     *
     * Pattern for pre-authenticated tests:
     *   1. Set session cookie directly
     *   2. Reload page -- browser includes the cookie in the request
     *   3. Test is now on an authenticated page without clicking Login
     */
    public void setAuthCookie(String sessionId) {
        Cookie cookie = new Cookie("session_id", sessionId);
        cookie.url = FrameworkConfig.getBaseUrl();
        cookie.httpOnly = true;
        cookie.secure = false; // false for local/staging HTTP
        context.addCookies(List.of(cookie));
    }

    /**
     * Removes all cookies from the browser context.
     */
    public void clearAllCookies() {
        context.clearCookies();
        log.info("All cookies cleared");
    }

    // ---- localStorage ------------------------------------------------------------------------------------------------------------

    /**
     * Sets a localStorage item.
     *
     * localStorage.setItem(key, value) stores the value as a string.
     * Objects must be JSON.stringify'd before storing.
     */
    public void setLocalStorageItem(String key, String value) {
        page.evaluate("([k,v]) => localStorage.setItem(k, v)", new Object[]{key, value});
        log.info("localStorage[{}] = {}", key, value);
    }

    /**
     * Gets a localStorage item by key.
     * Returns null (JS) if the key doesn't exist.
     */
    public String getLocalStorageItem(String key) {
        Object result = page.evaluate("k => localStorage.getItem(k)", key);
        return result != null ? result.toString() : null;
    }

    /**
     * Removes a localStorage item by key.
     */
    public void removeLocalStorageItem(String key) {
        page.evaluate("k => localStorage.removeItem(k)", key);
        log.info("localStorage[{}] removed", key);
    }

    /**
     * Clears all localStorage entries.
     */
    public void clearLocalStorage() {
        page.evaluate("() => localStorage.clear()");
        log.info("localStorage cleared");
    }

    /**
     * Returns the total number of localStorage entries.
     */
    public int getLocalStorageSize() {
        return ((Number) page.evaluate("() => localStorage.length")).intValue();
    }

    // ---- sessionStorage --------------------------------------------------------------------------------------------------------

    /** Sets a sessionStorage item. */
    public void setSessionStorageItem(String key, String value) {
        page.evaluate("([k,v]) => sessionStorage.setItem(k, v)", new Object[]{key, value});
    }

    /** Gets a sessionStorage item. */
    public String getSessionStorageItem(String key) {
        Object result = page.evaluate("k => sessionStorage.getItem(k)", key);
        return result != null ? result.toString() : null;
    }

    /** Clears all sessionStorage entries. */
    public void clearSessionStorage() {
        page.evaluate("() => sessionStorage.clear()");
    }

    // ---- Storage state export / import --------------------------------------------------------------------------

    /**
     * Exports the entire browser storage state (cookies + localStorage) to a JSON file.
     *
     * Use case: log in once, save the state, then restore it in all subsequent tests
     * to skip the login step -- dramatically speeds up test suites.
     *
     * Load it back: browser.newContext(new Browser.NewContextOptions().setStorageStatePath(path))
     */
    public void saveStorageState(String outputPath) {
        context.storageState(
            new BrowserContext.StorageStateOptions()
                .setPath(java.nio.file.Paths.get(outputPath))
        );
        log.info("Storage state saved to: {}", outputPath);
    }

}
