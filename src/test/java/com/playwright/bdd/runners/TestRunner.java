package com.playwright.bdd.runners;

import org.junit.platform.suite.api.*;

/**
 * TestRunner -- JUnit 5 Platform Suite that wires Cucumber into the JUnit engine.
 *
 * +------------------------------------------------------------------------------------------------------------------------------------------+
 * |  How Cucumber + JUnit 5 work together                               |
 * |                                                                     |
 * |  1. @Suite              : marks this as a JUnit Platform Suite      |
 * |  2. @IncludeEngines     : tells JUnit to use cucumber's engine      |
 * |  3. @ConfigurationParameter : passes cucumber options               |
 * |                                                                     |
 * |  Run specific tags:                                                 |
 * |    mvn test -Dcucumber.filter.tags="@smoke"                        |
 * |    mvn test -Dcucumber.filter.tags="@smoke and not @slow"          |
 * |    mvn test -Dcucumber.filter.tags="@login or @forms"              |
 * |                                                                     |
 * |  Run specific feature file:                                         |
 * |    mvn test -Dcucumber.features="src/test/resources/features/01_basic" |
 * +------------------------------------------------------------------------------------------------------------------------------------------+
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")    // scan all feature files under classpath:features/
@ConfigurationParameters({

    // ---- Glue -- where Cucumber looks for step definitions and hooks ----------
    @ConfigurationParameter(
        key = "cucumber.glue",
        value = "com.playwright.bdd"   // scans hooks, stepdefs, context packages
    ),

    // ---- Plugin -- reporting formats --
    // Annotation values must be compile-time string constants (no String.join allowed)
    @ConfigurationParameter(
        key = "cucumber.plugin",
        value = "pretty,html:test-output/cucumber-report.html,json:test-output/cucumber-report.json,junit:test-output/cucumber-report.xml,io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
    ),

    // ---- Tags -- filter scenarios (overridable via -Dcucumber.filter.tags) --
    @ConfigurationParameter(
        key = "cucumber.filter.tags",
        value = "not @wip"    // skip work-in-progress scenarios; run everything else
    ),

    // ---- Monochrome -- clean console output (no ANSI color codes) ------------
    @ConfigurationParameter(
        key = "cucumber.ansi-colors.disabled",
        value = "false"       // true = disable colors (useful in CI logs)
    ),

    // ---- Publish -- Cucumber Cloud report (opt-in) ------------------------------------------
    // Uncomment to auto-publish results to reports.cucumber.io
    // @ConfigurationParameter(key = "cucumber.publish.enabled", value = "true"),

    // ---- Parallel execution ----------------------------------------------------------------------------------------
    // Cucumber JUnit Platform supports parallel execution out of the box.
    // Configure in junit-platform.properties (see src/test/resources/).
    @ConfigurationParameter(
        key = "cucumber.execution.parallel.enabled",
        value = "false"       // set true to run scenarios in parallel
    ),
})
public class TestRunner {
    /*
     * This class intentionally has no methods or fields.
     *
     * JUnit Platform Suite discovers it and hands control to Cucumber's engine.
     * All configuration is done through @ConfigurationParameter annotations above.
     *
     * To run:
     *   mvn test                                -- all non-@wip scenarios
     *   mvn test -Dcucumber.filter.tags="@smoke"-- only smoke scenarios
     *   mvn test -Dbrowser=firefox              -- run on Firefox
     *   mvn test -Dheadless=false               -- visible browser window
     */
}
