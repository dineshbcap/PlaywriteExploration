package com.playwright.bdd.stepdefs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.microsoft.playwright.Page;
import com.playwright.bdd.context.ScenarioContext;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

/**
 * MultiTabSteps -- step definitions for multi-tab and popup window scenarios.
 */
public class MultiTabSteps {
    private static final Logger log = LoggerFactory.getLogger(MultiTabSteps.class);


    private final ScenarioContext ctx;
    private Page newTab; // hold reference to the newly opened tab

    public MultiTabSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Given("I am on the windows page")
    public void iAmOnWindowsPage() {
        ctx.getMultiTabPage().open();
    }

    @When("I click the link to open a new tab")
    public void iClickLinkToOpenNewTab() {
        newTab = ctx.getMultiTabPage().clickLinkAndGetNewTab();
        // Store in scenario context for cross-step access
        ctx.set("newTab", newTab);
    }

    @Then("a new tab should be opened")
    public void newTabShouldBeOpened() {
        Assertions.assertThat(ctx.getMultiTabPage().getTabCount())
            .isGreaterThan(1);
    }

    @Then("the new tab URL should contain {string}")
    public void newTabUrlShouldContain(String urlPart) {
        Page tab = ctx.get("newTab", Page.class);
        Assertions.assertThat(tab.url()).contains(urlPart);
    }

    @Then("the new tab title should be {string}")
    public void newTabTitleShouldBe(String expectedTitle) {
        Page tab = ctx.get("newTab", Page.class);
        Assertions.assertThat(tab.title()).isEqualTo(expectedTitle);
    }

    @When("I switch back to the original tab")
    public void iSwitchBackToOriginalTab() {
        ctx.getMultiTabPage().switchToTabByIndex(0);
    }

    @When("I close the new tab")
    public void iCloseNewTab() {
        Page tab = ctx.get("newTab", Page.class);
        ctx.getMultiTabPage().closeTab(tab);
    }

    @Then("only one tab should be open")
    public void onlyOneTabShouldBeOpen() {
        Assertions.assertThat(ctx.getMultiTabPage().getTabCount()).isEqualTo(1);
    }

    @Then("there should be {int} tabs open")
    public void thereShouldBeTabsOpen(int count) {
        Assertions.assertThat(ctx.getMultiTabPage().getTabCount()).isEqualTo(count);
    }
}
