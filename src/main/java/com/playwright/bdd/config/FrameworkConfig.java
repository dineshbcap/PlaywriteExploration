package com.playwright.bdd.config;

import com.playwright.bdd.enums.BrowserType;

/**
 * Central configuration class -- reads system properties set by Maven Surefire.
 *
 * All values can be overridden at runtime:
 *   mvn test -Dbrowser=firefox -Dheadless=false -DslowMo=500
 *
 * Design: singleton-style static getters so any class can read config without
 * passing an object around. No Spring/CDI required.
 */
public final class FrameworkConfig {

    // Private constructor -- utility class, never instantiated
    private FrameworkConfig() {}

    // ---- Browser settings --------------------------------------------------------------------------------------------------------

    /**
     * Which browser engine to use.
     * Reads -Dbrowser system property; falls back to CHROMIUM.
     */
    public static BrowserType getBrowserType() {
        return BrowserType.from(System.getProperty("browser", "chromium"));
    }

    /**
     * Run browsers without a visible UI.
     * Set -Dheadless=false to watch tests in real time (great for debugging).
     */
    public static boolean isHeadless() {
        return Boolean.parseBoolean(System.getProperty("headless", "true"));
    }

    /**
     * Artificial delay (ms) between Playwright actions.
     * Useful when demonstrating tests to stakeholders or debugging flakiness.
     * 0 = full speed.
     */
    public static double getSlowMo() {
        return Double.parseDouble(System.getProperty("slowMo", "0"));
    }

    // ---- Application settings --------------------------------------------------------------------------------------------------

    /**
     * Root URL of the application under test.
     * Feature files reference page paths relative to this URL.
     */
    public static String getBaseUrl() {
        return System.getProperty("baseUrl", "https://the-internet.herokuapp.com");
    }

    // ---- Timeout settings ----------------------------------------------------------------------------------------------------------

    /**
     * Default action timeout in milliseconds.
     * Playwright auto-waits; this is the max time before a TimeoutError.
     */
    public static int getDefaultTimeout() {
        return Integer.parseInt(System.getProperty("defaultTimeout", "30000"));
    }

    /**
     * Navigation timeout -- how long to wait for page.navigate() to complete.
     */
    public static int getNavigationTimeout() {
        return Integer.parseInt(System.getProperty("navigationTimeout", "60000"));
    }

    // ---- Output / recording settings ------------------------------------------------------------------------------------

    /** Directory for screenshots captured on test failure. */
    public static String getScreenshotDir() {
        return System.getProperty("screenshotDir", "screenshots");
    }

    /** Directory for Playwright trace files (.zip). */
    public static String getTraceDir() {
        return System.getProperty("traceDir", "traces");
    }

    /** Directory for downloaded files. */
    public static String getDownloadDir() {
        return System.getProperty("downloadDir", "downloads");
    }

    /**
     * Enable video recording for every test.
     * Videos are saved to the videos/ directory.
     */
    public static boolean isVideoEnabled() {
        return Boolean.parseBoolean(System.getProperty("video", "false"));
    }

    /**
     * Enable Playwright tracing (screenshots + network + DOM snapshots).
     * Open with: npx playwright show-trace trace.zip
     */
    public static boolean isTracingEnabled() {
        return Boolean.parseBoolean(System.getProperty("tracing", "false"));
    }

    // ---- Viewport settings --------------------------------------------------------------------------------------------------------

    public static int getViewportWidth() {
        return Integer.parseInt(System.getProperty("viewportWidth", "1280"));
    }

    public static int getViewportHeight() {
        return Integer.parseInt(System.getProperty("viewportHeight", "720"));
    }
}
