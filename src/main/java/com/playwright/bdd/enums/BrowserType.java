package com.playwright.bdd.enums;

/**
 * Supported browser types in Playwright.
 *
 * Playwright ships with three browser engines out of the box:
 *   CHROMIUM -- Open-source base of Chrome/Edge. Fastest, widest JS support.
 *   FIREFOX  -- Mozilla Firefox engine. Good for compatibility checks.
 *   WEBKIT   -- Apple's engine (powers Safari). Essential for iOS/macOS coverage.
 *
 * Usage:
 *   BrowserType bt = BrowserType.from(System.getProperty("browser", "chromium"));
 */
public enum BrowserType {

    CHROMIUM("chromium"),
    FIREFOX("firefox"),
    WEBKIT("webkit");

    private final String value;

    BrowserType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    /**
     * Case-insensitive lookup. Falls back to CHROMIUM if the string doesn't match.
     * This prevents test runs from failing silently due to a typo in -Dbrowser=.
     */
    public static BrowserType from(String name) {
        for (BrowserType bt : values()) {
            if (bt.value.equalsIgnoreCase(name)) {
                return bt;
            }
        }
        return CHROMIUM; // safe default
    }
}
