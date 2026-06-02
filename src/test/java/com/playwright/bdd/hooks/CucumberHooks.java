package com.playwright.bdd.hooks;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.playwright.bdd.config.BrowserManager;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * CucumberHooks -- lifecycle hooks for every Cucumber scenario.
 *
 * +------------------------------------------------------------------------------------------------------------------------------------------+
 * |  Hook execution order                                               |
 * |                                                                     |
 * |  @BeforeAll    -- runs ONCE before all scenarios (suite setup)       |
 * |  @Before       -- runs before EACH scenario (browser launch)        |
 * |  --- scenario steps execute ---                                     |
 * |  @After        -- runs after EACH scenario (cleanup, screenshot)    |
 * |  @AfterAll     -- runs ONCE after all scenarios (suite teardown)    |
 * |                                                                     |
 * |  @Before/@After can be scoped with tags:                           |
 * |    @Before("@slow") -- only runs for scenarios tagged @slow         |
 * +------------------------------------------------------------------------------------------------------------------------------------------+
 *
 * Note: This class has NO constructor injection (no ScenarioContext).
 * Hooks are stateless -- they only call BrowserManager.
 */
public class CucumberHooks {
    private static final Logger log = LoggerFactory.getLogger(CucumberHooks.class);


    // ---- Suite-level setup/teardown --------------------------------------------------------------------------------

    /**
     * Runs ONCE before any scenario.
     * Use for: installing Playwright browsers, creating output directories.
     *
     * Playwright browsers must be installed before tests run.
     * In CI: run `mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install"` first.
     * Or call Playwright.create().chromium().install() here.
     */
    @BeforeAll
    public static void globalSetup() {
        log.info("===========================================");
        log.info("     Playwright Java BDD Test Suite        ");
        log.info("===========================================");

        // Ensure output directories exist
        createDirIfAbsent("screenshots");
        createDirIfAbsent("traces");
        createDirIfAbsent("downloads");
        createDirIfAbsent("videos");
        createDirIfAbsent("test-output");

        log.info("Output directories ready");
    }

    @AfterAll
    public static void globalTeardown() {
        log.info("===========================================");
        log.info("          Test Suite Complete              ");
        log.info("===========================================");
    }

    // ---- Scenario-level setup/teardown --------------------------------------------------------------------------

    /**
     * Runs before EACH scenario.
     *
     * Scenario object gives access to:
     *   - scenario.getName()    -- scenario title
     *   - scenario.getTags()    -- attached tags (@smoke, @regression)
     *   - scenario.getId()      -- unique ID for the scenario
     *   - scenario.getStatus()  -- PASSED, FAILED, SKIPPED (in @After)
     */
    @Before(order = 1)
    public void beforeEachScenario(Scenario scenario) {
        log.info("------------------------------------------------------------------------------------");
        log.info("STARTING: {}", scenario.getName());
        log.info("Tags: {}", scenario.getSourceTagNames());

        // Launch browser + context + page for this scenario
        BrowserManager.initBrowser();

        log.info("Browser ready for: {}", scenario.getName());
    }

    /**
     * Runs after EACH scenario.
     *
     * Key responsibilities:
     *   1. Save failure screenshot (attached to Cucumber/Allure report)
     *   2. Save trace file (if tracing enabled)
     *   3. Close browser
     */
    @After(order = 1)
    public void afterEachScenario(Scenario scenario) {
        boolean failed = scenario.isFailed();

        if (failed) {
            log.warn("FAILED: {}", scenario.getName());
            // Attach screenshot to Cucumber HTML report
            attachScreenshotToReport(scenario);
        } else {
            log.info("PASSED: {}", scenario.getName());
        }

        // Close browser (also saves trace if enabled)
        BrowserManager.closeBrowser(scenario.getName(), failed);

        log.info("------------------------------------------------------------------------------------");
    }

    // ---- Tag-scoped hooks ----------------------------------------------------------------------------------------------------

    /**
     * Runs before scenarios tagged @slow -- increases timeout for slow tests.
     * Tag: @slow in feature file
     */
    @Before("@slow")
    public void beforeSlowScenario(Scenario scenario) {
        log.info("Applying extended timeout for slow scenario: {}", scenario.getName());
        // Extend the default timeout for this scenario's page
        if (BrowserManager.getPage() != null) {
            BrowserManager.getPage().setDefaultTimeout(60000); // 60s instead of 30s
        }
    }

    /**
     * Runs before scenarios tagged @network -- enables network interception logging.
     */
    @Before("@network")
    public void beforeNetworkScenario(Scenario scenario) {
        log.info("Enabling network request logging for: {}", scenario.getName());
        BrowserManager.getPage().onRequest(req ->
            log.debug("→ {} {}", req.method(), req.url())
        );
        BrowserManager.getPage().onResponse(resp ->
            log.debug("← {} {}", resp.status(), resp.url())
        );
    }

    // ---- Helpers ----------------------------------------------------------------------------------------------------------------------

    /**
     * Captures a screenshot and attaches it to the Cucumber report.
     *
     * scenario.attach() adds binary data to the scenario's report:
     *   - First arg:  byte[] data
     *   - Second arg: MIME type ("image/png")
     *   - Third arg:  display name in the report
     */
    private void attachScreenshotToReport(Scenario scenario) {
        try {
            byte[] screenshot = BrowserManager.getPage()
                .screenshot(
                    new com.microsoft.playwright.Page.ScreenshotOptions().setFullPage(true)
                );
            scenario.attach(screenshot, "image/png", "Failure Screenshot");
            log.info("Screenshot attached to report for: {}", scenario.getName());
        } catch (Exception e) {
            log.error("Failed to capture screenshot: {}", e.getMessage());
        }
    }

    private static void createDirIfAbsent(String dirName) {
        try {
            Files.createDirectories(Paths.get(dirName));
        } catch (IOException e) {
            log.warn("Could not create directory {}: {}", dirName, e.getMessage());
        }
    }
}
