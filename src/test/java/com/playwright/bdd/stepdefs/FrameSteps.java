package com.playwright.bdd.stepdefs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.playwright.bdd.context.ScenarioContext;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

/**
 * FrameSteps -- step definitions for iframe interactions.
 */
public class FrameSteps {
    private static final Logger log = LoggerFactory.getLogger(FrameSteps.class);


    private final ScenarioContext ctx;

    public FrameSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Given("I am on the iframe page")
    public void iAmOnIframePage() {
        ctx.getFramesPage().open();
    }

    @When("I set the iframe text to {string}")
    public void iSetIframeTextTo(String text) {
        ctx.getFramesPage().setIframeText(text);
    }

    @Then("the iframe should contain text {string}")
    public void iframeShouldContainText(String expected) {
        String actual = ctx.getFramesPage().getIframeText();
        Assertions.assertThat(actual).contains(expected);
    }

    @Then("the page should have more than {int} frames")
    public void pageShouldHaveMoreThanFrames(int count) {
        Assertions.assertThat(ctx.getFramesPage().getFrameCount())
            .isGreaterThan(count);
    }
}
