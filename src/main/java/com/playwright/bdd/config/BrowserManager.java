package com.playwright.bdd.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.microsoft.playwright.*;
import com.playwright.bdd.enums.BrowserType;

// Alias Playwright's BrowserType.LaunchOptions to avoid collision with our enum


import java.nio.file.Paths;
import java.util.Arrays;

/**
 * BrowserManager -- thread-safe Playwright lifecycle manager.
 *
 * Playwright object hierarchy (must be created in order, closed in reverse):
 *   Playwright  →  Browser  →  BrowserContext  →  Page
 *
 * ThreadLocal ensures each parallel test thread has its own isolated
 * Playwright + Browser + BrowserContext + Page, preventing interference.
 *
 * Typical usage (managed by CucumberHooks):
 *   BrowserManager.initBrowser();
 *   Page page = BrowserManager.getPage();
 *   // ... run test ...
 *   BrowserManager.closeBrowser();
 */
public class BrowserManager {
    private static final Logger log = LoggerFactory.getLogger(BrowserManager.class);


    // ---- ThreadLocal storage -- one set per parallel thread ----------------------------------

    /** Playwright instance: the entry point to all browser engines */
    private static final ThreadLocal<Playwright> playwrightLocal = new ThreadLocal<>();

    /** Browser instance: represents a running browser process */
    private static final ThreadLocal<Browser> browserLocal = new ThreadLocal<>();

    /**
     * BrowserContext: an isolated browser session (own cookies, storage,
     * permissions). Think of it as a fresh incognito window.
     */
    private static final ThreadLocal<BrowserContext> contextLocal = new ThreadLocal<>();

    /** Page: a single browser tab */
    private static final ThreadLocal<Page> pageLocal = new ThreadLocal<>();

    // Private constructor -- static utility class
    private BrowserManager() {}

    // ---- Initialisation ------------------------------------------------------------------------------------------------------------

    /**
     * Creates Playwright → Browser → BrowserContext → Page for the current thread.
     * Called once per test scenario in CucumberHooks @Before.
     */
    public static void initBrowser() {
        BrowserType browserType = FrameworkConfig.getBrowserType();
        boolean headless = FrameworkConfig.isHeadless();
        double slowMo = FrameworkConfig.getSlowMo();

        log.info("Launching {} | headless={} | slowMo={}ms", browserType.getValue(), headless, slowMo);

        // Step 1 -- Create the Playwright instance (manages browser processes)
        Playwright playwright = Playwright.create();
        playwrightLocal.set(playwright);

        // Step 2 -- Launch the browser process
        Browser browser = launchBrowser(playwright, browserType, headless, slowMo);
        browserLocal.set(browser);

        // Step 3 -- Create a BrowserContext (isolated session)
        BrowserContext context = createContext(browser);
        contextLocal.set(context);

        // Step 4 -- Open the first tab (Page)
        Page page = context.newPage();
        // Apply default timeouts globally so every locator inherits them
        page.setDefaultTimeout(FrameworkConfig.getDefaultTimeout());
        page.setDefaultNavigationTimeout(FrameworkConfig.getNavigationTimeout());
        pageLocal.set(page);

        log.info("Browser ready: {}", browserType.getValue());
    }

    /**
     * Launches the correct browser engine based on configuration.
     *
     * BrowserType.launchOptions() builder:
     *   - setHeadless()  : true = no UI (CI), false = visible window (debug)
     *   - setSlowMo()    : artificial delay between actions (ms)
     *   - setArgs()      : extra CLI flags (Chromium only shown here)
     */
    private static Browser launchBrowser(Playwright pw, BrowserType type, boolean headless, double slowMo) {
        return switch (type) {
            case CHROMIUM -> pw.chromium().launch(
                new com.microsoft.playwright.BrowserType.LaunchOptions()
                    .setHeadless(headless)
                    .setSlowMo(slowMo)
                    // Chromium-specific: disable hardware acceleration in CI containers
                    .setArgs(Arrays.asList("--disable-gpu", "--no-sandbox"))
            );
            case FIREFOX -> pw.firefox().launch(
                new com.microsoft.playwright.BrowserType.LaunchOptions()
                    .setHeadless(headless)
                    .setSlowMo(slowMo)
            );
            case WEBKIT -> pw.webkit().launch(
                new com.microsoft.playwright.BrowserType.LaunchOptions()
                    .setHeadless(headless)
                    .setSlowMo(slowMo)
            );
        };
    }

    /**
     * Creates a BrowserContext with shared settings:
     *   - Viewport size (matches FrameworkConfig)
     *   - Accept-Language / locale
     *   - Download directory
     *   - Video recording (optional)
     *   - Ignore HTTPS errors (useful for self-signed certs in staging)
     */
    private static BrowserContext createContext(Browser browser) {
        Browser.NewContextOptions opts = new Browser.NewContextOptions()
            .setViewportSize(
                FrameworkConfig.getViewportWidth(),
                FrameworkConfig.getViewportHeight()
            )
            .setLocale("en-US")
            .setTimezoneId("America/New_York")
            // Accept downloads automatically (required for file-download tests)
            .setAcceptDownloads(true)
            // Ignore HTTPS certificate errors -- OK for test environments
            .setIgnoreHTTPSErrors(true);

        // Enable video recording if configured
        if (FrameworkConfig.isVideoEnabled()) {
            opts.setRecordVideoDir(Paths.get("videos"))
                .setRecordVideoSize(
                    FrameworkConfig.getViewportWidth(),
                    FrameworkConfig.getViewportHeight()
                );
        }

        BrowserContext context = browser.newContext(opts);

        // Start tracing if enabled (captures screenshots + network + DOM for each step)
        if (FrameworkConfig.isTracingEnabled()) {
            context.tracing().start(
                new Tracing.StartOptions()
                    .setScreenshots(true)   // screenshot per action
                    .setSnapshots(true)     // DOM + CSS snapshot per action
                    .setSources(true)       // embed source code references
            );
        }

        return context;
    }

    // ---- Accessors ------------------------------------------------------------------------------------------------------------------------

    /** Returns the Page for the current thread. Throws if not initialised. */
    public static Page getPage() {
        Page page = pageLocal.get();
        if (page == null) {
            throw new IllegalStateException("Page not initialised -- call BrowserManager.initBrowser() first");
        }
        return page;
    }

    /** Returns the BrowserContext for the current thread. */
    public static BrowserContext getContext() {
        return contextLocal.get();
    }

    /** Returns the Browser for the current thread. */
    public static Browser getBrowser() {
        return browserLocal.get();
    }

    // ---- Cleanup ----------------------------------------------------------------------------------------------------------------------------

    /**
     * Saves trace file (if tracing), then closes Page → Context → Browser → Playwright.
     * Called in CucumberHooks @After.
     *
     * @param scenarioName used to name the trace file for easy identification
     * @param failed       if true, a screenshot is saved before closing
     */
    public static void closeBrowser(String scenarioName, boolean failed) {
        try {
            // Capture failure screenshot before anything is closed
            if (failed && pageLocal.get() != null) {
                String safeName = scenarioName.replaceAll("[^a-zA-Z0-9_\\-]", "_");
                pageLocal.get().screenshot(
                    new Page.ScreenshotOptions()
                        .setPath(Paths.get(FrameworkConfig.getScreenshotDir(), safeName + "_FAILED.png"))
                        .setFullPage(true)
                );
                log.warn("Failure screenshot saved: {}/{}_FAILED.png", FrameworkConfig.getScreenshotDir(), safeName);
            }

            // Stop tracing and save to file
            if (FrameworkConfig.isTracingEnabled() && contextLocal.get() != null) {
                String safeName = scenarioName.replaceAll("[^a-zA-Z0-9_\\-]", "_");
                contextLocal.get().tracing().stop(
                    new Tracing.StopOptions()
                        .setPath(Paths.get(FrameworkConfig.getTraceDir(), safeName + ".zip"))
                );
                log.info("Trace saved: {}/{}.zip", FrameworkConfig.getTraceDir(), safeName);
            }
        } catch (Exception e) {
            log.error("Error during post-test cleanup: {}", e.getMessage());
        } finally {
            // Always close in reverse creation order
            closeSilently("Page",           pageLocal.get(),       pageLocal);
            closeSilently("BrowserContext", contextLocal.get(),    contextLocal);
            closeSilently("Browser",        browserLocal.get(),    browserLocal);
            closeSilently("Playwright",     playwrightLocal.get(), playwrightLocal);
        }
    }

    /** Closes an AutoCloseable and removes it from the ThreadLocal. */
    private static <T extends AutoCloseable> void closeSilently(String name, T resource, ThreadLocal<T> local) {
        if (resource != null) {
            try {
                resource.close();
                local.remove();
                log.debug("{} closed", name);
            } catch (Exception e) {
                log.warn("Failed to close {}: {}", name, e.getMessage());
            }
        }
    }
}
