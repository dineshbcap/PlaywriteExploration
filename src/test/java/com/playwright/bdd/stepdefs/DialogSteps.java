package com.playwright.bdd.stepdefs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.playwright.bdd.context.ScenarioContext;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

/**
 * DialogSteps -- step definitions for browser dialog handling.
 */
public class DialogSteps {
    private static final Logger log = LoggerFactory.getLogger(DialogSteps.class);


    private final ScenarioContext ctx;

    public DialogSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Given("I am on the JavaScript alerts page")
    public void iAmOnJsAlertsPage() {
        ctx.getDialogsPage().open();
    }

    // ---- Alert steps --------------------------------------------------------------------------------------------------------------

    @When("I click the JS Alert button and accept")
    public void iClickJsAlertAndAccept() {
        ctx.getDialogsPage().clickAlertAndAccept();
    }

    @Then("the alert result should say {string}")
    public void alertResultShouldSay(String expected) {
        Assertions.assertThat(ctx.getDialogsPage().getResultText())
            .contains(expected);
    }

    // ---- Confirm steps ----------------------------------------------------------------------------------------------------------

    @When("I click the JS Confirm button and accept")
    public void iClickJsConfirmAndAccept() {
        ctx.getDialogsPage().clickConfirmAndAccept();
    }

    @When("I click the JS Confirm button and dismiss")
    public void iClickJsConfirmAndDismiss() {
        ctx.getDialogsPage().clickConfirmAndDismiss();
    }

    @Then("the confirm result should say {string}")
    public void confirmResultShouldSay(String expected) {
        Assertions.assertThat(ctx.getDialogsPage().getResultText())
            .contains(expected);
    }

    // ---- Prompt steps ------------------------------------------------------------------------------------------------------------

    @When("I click the JS Prompt button and enter {string}")
    public void iClickJsPromptAndEnter(String text) {
        ctx.getDialogsPage().clickPromptAndEnterText(text);
    }

    @When("I click the JS Prompt button and cancel")
    public void iClickJsPromptAndCancel() {
        ctx.getDialogsPage().clickPromptAndDismiss();
    }

    @Then("the prompt result should contain {string}")
    public void promptResultShouldContain(String expected) {
        Assertions.assertThat(ctx.getDialogsPage().getResultText())
            .contains(expected);
    }
}
