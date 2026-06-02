package com.playwright.bdd.stepdefs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.playwright.bdd.context.ScenarioContext;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * FormInteractionSteps -- step definitions for form controls.
 *
 * Covers: dropdowns, checkboxes, radio buttons, file upload, number inputs.
 */
public class FormInteractionSteps {
    private static final Logger log = LoggerFactory.getLogger(FormInteractionSteps.class);


    private final ScenarioContext ctx;

    public FormInteractionSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    // ---- Dropdown steps --------------------------------------------------------------------------------------------------------

    @Given("I am on the dropdown page")
    public void iAmOnDropdownPage() {
        ctx.getFormPage().openDropdownPage();
    }

    @When("I select {string} from the dropdown")
    public void iSelectFromDropdown(String label) {
        ctx.getFormPage().selectDropdownByLabel(label);
    }

    @When("I select dropdown option by value {string}")
    public void iSelectDropdownByValue(String value) {
        ctx.getFormPage().selectDropdownByValue(value);
    }

    @When("I select dropdown option at index {int}")
    public void iSelectDropdownAtIndex(int index) {
        ctx.getFormPage().selectDropdownByIndex(index);
    }

    @Then("the selected dropdown option should be {string}")
    public void selectedDropdownShouldBe(String expectedLabel) {
        String actual = ctx.getFormPage().getSelectedDropdownValue();
        // AssertJ for fluent assertion with clear error messages
        Assertions.assertThat(actual)
            .as("Selected dropdown value")
            .isEqualTo(expectedLabel);
    }

    @Then("the dropdown should have {int} options")
    public void dropdownShouldHaveOptions(int expectedCount) {
        int actual = ctx.getFormPage().getAllDropdownOptions().size();
        Assertions.assertThat(actual).isEqualTo(expectedCount);
    }

    // ---- Checkbox steps --------------------------------------------------------------------------------------------------------

    @Given("I am on the checkboxes page")
    public void iAmOnCheckboxesPage() {
        ctx.getFormPage().openCheckboxPage();
    }

    @When("I check the checkbox")
    public void iCheckCheckbox() {
        ctx.getFormPage().checkCheckbox();
    }

    @When("I uncheck the checkbox")
    public void iUncheckCheckbox() {
        ctx.getFormPage().uncheckCheckbox();
    }

    @Then("the checkbox should be checked")
    public void checkboxShouldBeChecked() {
        // Playwright assertion -- auto-retries until checked or timeout
        assertThat(ctx.getPage().locator("input[type='checkbox']").first()).isChecked();
    }

    @Then("the checkbox should be unchecked")
    public void checkboxShouldBeUnchecked() {
        assertThat(ctx.getPage().locator("input[type='checkbox']").first()).not().isChecked();
    }

    // ---- Number input steps ------------------------------------------------------------------------------------------------

    @Given("I am on the number input page")
    public void iAmOnNumberInputPage() {
        ctx.getFormPage().openNumberInputPage();
    }

    @When("I type {string} in the number input")
    public void iTypeInNumberInput(String value) {
        ctx.getFormPage().fillNumberInput(value);
    }

    @When("I increment the number input {int} times")
    public void iIncrementNumberInput(int times) {
        ctx.getFormPage().incrementNumberInput(times);
    }

    @When("I decrement the number input {int} times")
    public void iDecrementNumberInput(int times) {
        ctx.getFormPage().decrementNumberInput(times);
    }

    @Then("the number input should show {string}")
    public void numberInputShouldShow(String expectedValue) {
        // inputValue() reads the value property, not the text content
        assertThat(ctx.getPage().locator("input[type='number']"))
            .hasValue(expectedValue);
    }

    // ---- File upload steps --------------------------------------------------------------------------------------------------

    @Given("I am on the file upload page")
    public void iAmOnFileUploadPage() {
        ctx.getFormPage().openFileUploadPage();
    }

    @When("I upload the file {string}")
    public void iUploadFile(String filePath) {
        ctx.getFormPage().uploadFile(filePath);
    }

    @When("I submit the file upload")
    public void iSubmitFileUpload() {
        ctx.getFormPage().submitUpload();
    }

    @Then("the uploaded file name should be {string}")
    public void uploadedFileNameShouldBe(String expectedName) {
        String actual = ctx.getFormPage().getUploadedFileName();
        Assertions.assertThat(actual).isEqualTo(expectedName);
    }
}
