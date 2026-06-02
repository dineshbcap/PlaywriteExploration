package com.playwright.bdd.stepdefs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.playwright.bdd.context.ScenarioContext;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

/**
 * WaitSteps -- step definitions for explicit and implicit wait strategies.
 */
public class WaitSteps {
    private static final Logger log = LoggerFactory.getLogger(WaitSteps.class);


    private final ScenarioContext ctx;

    public WaitSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Given("I am on the dynamic loading page")
    public void iAmOnDynamicLoadingPage() {
        ctx.getWaitPage().openDynamicLoadingPage();
    }

    @Given("I am on the dynamic controls page")
    public void iAmOnDynamicControlsPage() {
        ctx.getWaitPage().openDynamicControlsPage();
    }

    @When("I click the Start button and wait for content")
    public void iClickStartAndWait() {
        ctx.getWaitPage().clickStartAndWait();
    }

    @Then("the loaded content should be visible")
    public void loadedContentShouldBeVisible() {
        Assertions.assertThat(ctx.getWaitPage().getLoadedText())
            .isNotEmpty();
    }

    @Then("the loaded text should say {string}")
    public void loadedTextShouldSay(String expected) {
        Assertions.assertThat(ctx.getWaitPage().getLoadedText())
            .isEqualTo(expected);
    }

    @When("I remove the checkbox and wait")
    public void iRemoveCheckbox() {
        ctx.getWaitPage().removeCheckbox();
    }

    @When("I enable the text input")
    public void iEnableTextInput() {
        ctx.getWaitPage().enableTextInput();
    }

    @Then("the text input should be enabled")
    public void textInputShouldBeEnabled() {
        Assertions.assertThat(ctx.getWaitPage().isTextInputEnabled()).isTrue();
    }

    @Then("the wait message should say {string}")
    public void waitMessageShouldSay(String expected) {
        Assertions.assertThat(ctx.getWaitPage().getWaitMessage())
            .contains(expected);
    }

    @When("I wait for the URL to contain {string}")
    public void iWaitForUrlToContain(String urlPart) {
        ctx.getWaitPage().waitForUrlContaining(urlPart);
    }

    @When("I wait for the page to be fully loaded")
    public void iWaitForPageLoaded() {
        ctx.getWaitPage().waitForPageFullyLoaded();
    }
}
