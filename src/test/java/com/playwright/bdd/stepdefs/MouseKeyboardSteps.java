package com.playwright.bdd.stepdefs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.playwright.bdd.context.ScenarioContext;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * MouseKeyboardSteps -- step definitions for mouse and keyboard interactions.
 */
public class MouseKeyboardSteps {
    private static final Logger log = LoggerFactory.getLogger(MouseKeyboardSteps.class);


    private final ScenarioContext ctx;

    public MouseKeyboardSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    // ---- Hover steps --------------------------------------------------------------------------------------------------------------

    @Given("I am on the hovers page")
    public void iAmOnHoversPage() {
        ctx.getMouseKeyboardPage().openHoversPage();
    }

    @When("I hover over the image at index {int}")
    public void iHoverOverImageAtIndex(int index) {
        ctx.getMouseKeyboardPage().hoverOverImage(index);
    }

    @Then("the hover caption at index {int} should be visible")
    public void hoverCaptionShouldBeVisible(int index) {
        Assertions.assertThat(ctx.getMouseKeyboardPage().isHoverCaptionVisible(index))
            .as("Hover caption at index " + index + " should be visible")
            .isTrue();
    }

    // ---- Drag and drop steps ----------------------------------------------------------------------------------------------

    @Given("I am on the drag and drop page")
    public void iAmOnDragDropPage() {
        ctx.getMouseKeyboardPage().openDragDropPage();
    }

    @When("I drag column A onto column B")
    public void iDragColumnAOntoColumnB() {
        ctx.getMouseKeyboardPage().dragAndDrop();
    }

    @Then("column A should display {string}")
    public void columnAShouldDisplay(String expectedText) {
        Assertions.assertThat(ctx.getMouseKeyboardPage().getDragColumnAText())
            .isEqualTo(expectedText);
    }

    @Then("column B should display {string}")
    public void columnBShouldDisplay(String expectedText) {
        Assertions.assertThat(ctx.getMouseKeyboardPage().getDragColumnBText())
            .isEqualTo(expectedText);
    }

    // ---- Double click steps --------------------------------------------------------------------------------------------------

    @When("I double click on {string}")
    public void iDoubleClickOn(String selector) {
        ctx.getMouseKeyboardPage().doubleClick(selector);
    }

    // ---- Right click steps --------------------------------------------------------------------------------------------------

    @Given("I am on the context menu page")
    public void iAmOnContextMenuPage() {
        ctx.getMouseKeyboardPage().openContextMenuPage();
    }

    @When("I right click on the context menu area")
    public void iRightClickContextMenu() {
        // Register dialog handler BEFORE clicking (dialog fires on right-click on this page)
        ctx.getPage().onceDialog(dialog -> {
            log.info("Context menu dialog: {}", dialog.message());
            dialog.accept();
        });
        ctx.getMouseKeyboardPage().rightClick();
    }

    // ---- Keyboard steps --------------------------------------------------------------------------------------------------------

    @Given("I am on the key press page")
    public void iAmOnKeyPressPage() {
        ctx.getMouseKeyboardPage().openKeyPressPage();
    }

    @When("I press the {string} key")
    public void iPressKey(String key) {
        ctx.getMouseKeyboardPage().pressKey(key);
    }

    @Then("the key press result should show {string}")
    public void keyPressResultShouldShow(String expectedKey) {
        String result = ctx.getMouseKeyboardPage().getKeyPressResult();
        Assertions.assertThat(result).contains(expectedKey);
    }
}
