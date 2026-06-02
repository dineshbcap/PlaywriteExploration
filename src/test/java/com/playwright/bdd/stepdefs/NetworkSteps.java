package com.playwright.bdd.stepdefs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.playwright.bdd.context.ScenarioContext;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * NetworkSteps -- step definitions for network interception, mocking, and monitoring.
 */
public class NetworkSteps {
    private static final Logger log = LoggerFactory.getLogger(NetworkSteps.class);


    private final ScenarioContext ctx;

    public NetworkSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    // ---- Route setup steps --------------------------------------------------------------------------------------------------

    @Given("I mock the API endpoint {string} to return status {int} with body {string}")
    public void iMockApiEndpoint(String urlPattern, int status, String body) {
        ctx.getNetworkPage().mockApiResponse(urlPattern, status, body);
    }

    @Given("I block all image requests")
    public void iBlockAllImageRequests() {
        ctx.getNetworkPage().blockImages();
    }

    @Given("I start capturing network requests")
    public void iStartCapturingRequests() {
        ctx.getNetworkPage().startCapturingRequests();
    }

    @Given("I mock the API {string} to return an error {int}")
    public void iMockApiError(String urlPattern, int statusCode) {
        ctx.getNetworkPage().mockApiError(urlPattern, statusCode, "Mocked error");
    }

    // ---- Assertion steps ------------------------------------------------------------------------------------------------------

    @Then("a request to {string} should have been made")
    public void requestToShouldHaveBeenMade(String urlSubstring) {
        Assertions.assertThat(ctx.getNetworkPage().wasRequestMadeMatching(urlSubstring))
            .as("Expected a request to URL containing: " + urlSubstring)
            .isTrue();
    }

    @Then("no request to {string} should have been made")
    public void noRequestToShouldHaveBeenMade(String urlSubstring) {
        Assertions.assertThat(ctx.getNetworkPage().wasRequestMadeMatching(urlSubstring))
            .as("Expected NO request to URL containing: " + urlSubstring)
            .isFalse();
    }

    @Then("at least {int} requests should have been captured")
    public void atLeastRequestsShouldHaveBeenCaptured(int minCount) {
        Assertions.assertThat(ctx.getNetworkPage().getCapturedRequests().size())
            .isGreaterThanOrEqualTo(minCount);
    }

    // ---- Wait for traffic steps ------------------------------------------------------------------------------------------

    @When("I navigate to {string} and wait for a response from {string}")
    public void iNavigateAndWaitForResponse(String path, String urlSubstring) {
        // waitForResponse with a predicate that checks if URL contains our substring
        ctx.getPage().waitForResponse(
            response -> response.url().contains(urlSubstring),
            () -> ctx.getPage().navigate(
                com.playwright.bdd.config.FrameworkConfig.getBaseUrl() + path
            )
        );
    }

    // ---- Cleanup steps ----------------------------------------------------------------------------------------------------------

    @When("I clear all route handlers")
    public void iClearAllRouteHandlers() {
        ctx.getNetworkPage().clearAllRoutes();
    }
}
