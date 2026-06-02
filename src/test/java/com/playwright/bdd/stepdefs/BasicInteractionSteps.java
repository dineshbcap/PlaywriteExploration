package com.playwright.bdd.stepdefs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.playwright.bdd.context.ScenarioContext;
import io.cucumber.java.en.*;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * BasicInteractionSteps -- step definitions for navigation, click, fill, assertions.
 *
 * +------------------------------------------------------------------------------------------------------------------------------------------+
 * |  Cucumber Step Definition Annotations                               |
 * |                                                                     |
 * |  @Given  -- precondition / context setup                             |
 * |  @When   -- action performed by the user                             |
 * |  @Then   -- expected outcome / assertion                             |
 * |  @And    -- continues previous Given/When/Then (same behaviour)      |
 * |  @But    -- negation variant of And (same behaviour)                 |
 * |                                                                     |
 * |  The string in the annotation is a Cucumber expression or regex     |
 * |  that matches step text in .feature files.                          |
 * |                                                                     |
 * |  Capture groups in curly braces are passed as method parameters:   |
 * |    {string}  → String  (quoted text: "hello")                      |
 * |    {int}     → int     (integer: 42)                               |
 * |    {double}  → double  (decimal: 3.14)                             |
 * +------------------------------------------------------------------------------------------------------------------------------------------+
 */
public class BasicInteractionSteps {
    private static final Logger log = LoggerFactory.getLogger(BasicInteractionSteps.class);


    // ScenarioContext is injected by PicoContainer -- holds shared page objects
    private final ScenarioContext ctx;

    public BasicInteractionSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    // ---- Navigation steps --------------------------------------------------------------------------------------------------

    @Given("I navigate to the login page")
    public void iNavigateToLoginPage() {
        ctx.getLoginPage().open();
    }

    @Given("I am on the login page")
    public void iAmOnLoginPage() {
        ctx.getLoginPage().open();
    }

    @Given("I navigate to {string}")
    public void iNavigateTo(String path) {
        ctx.getPage().navigate(
            com.playwright.bdd.config.FrameworkConfig.getBaseUrl() + path
        );
    }

    // ---- Login steps --------------------------------------------------------------------------------------------------------------

    @When("I enter username {string}")
    public void iEnterUsername(String username) {
        ctx.getLoginPage().enterUsername(username);
    }

    @When("I enter password {string}")
    public void iEnterPassword(String password) {
        ctx.getLoginPage().enterPassword(password);
    }

    @When("I click the Login button")
    public void iClickLoginButton() {
        ctx.getLoginPage().clickLogin();
    }

    @When("I login with username {string} and password {string}")
    public void iLoginWith(String username, String password) {
        ctx.getLoginPage().loginWith(username, password);
    }

    @When("I click Logout")
    public void iClickLogout() {
        ctx.getLoginPage().logout();
    }

    // ---- Assertion steps ------------------------------------------------------------------------------------------------------

    /**
     * assertThat() is Playwright's built-in assertion API.
     *
     * Key features:
     *  - Auto-retries until the assertion passes or times out
     *  - Async-aware: no need to wait manually before asserting
     *  - Clear error messages showing expected vs actual state
     *
     * assertThat(locator).isVisible()     -- element is visible
     * assertThat(locator).hasText("x")    -- element contains text
     * assertThat(locator).isEnabled()     -- element is not disabled
     * assertThat(locator).isChecked()     -- checkbox/radio is checked
     * assertThat(page).hasURL("...")      -- page URL matches
     * assertThat(page).hasTitle("...")    -- page title matches
     */
    @Then("I should see the success message")
    public void iShouldSeeSuccessMessage() {
        // Playwright's assertThat auto-waits for the condition to be true
        assertThat(ctx.getPage().locator(".flash.success")).isVisible();
    }

    @Then("I should see the error message")
    public void iShouldSeeErrorMessage() {
        assertThat(ctx.getPage().locator(".flash.error")).isVisible();
    }

    @Then("the flash message should contain {string}")
    public void flashMessageShouldContain(String expectedText) {
        // hasText() checks that the element's inner text contains the given string
        assertThat(ctx.getPage().locator(".flash"))
            .containsText(expectedText);
    }

    @Then("I should be on the secure page")
    public void iShouldBeOnSecurePage() {
        // assertThat(page) -- page-level assertions
        assertThat(ctx.getPage()).hasURL(Pattern.compile(".*secure.*"));
    }

    @Then("I should be logged out")
    public void iShouldBeLoggedOut() {
        assertThat(ctx.getPage()).hasURL(Pattern.compile(".*login.*"));
    }

    @Then("the page title should contain {string}")
    public void pageTitleShouldContain(String expectedTitle) {
        assertThat(ctx.getPage()).hasTitle(Pattern.compile(".*" + expectedTitle + ".*"));
    }

    @Then("the URL should contain {string}")
    public void urlShouldContain(String urlPart) {
        assertThat(ctx.getPage()).hasURL(Pattern.compile(".*" + urlPart + ".*"));
    }

    // ---- Element visibility steps ------------------------------------------------------------------------------------

    @Then("the element {string} should be visible")
    public void elementShouldBeVisible(String selector) {
        assertThat(ctx.getPage().locator(selector)).isVisible();
    }

    @Then("the element {string} should not be visible")
    public void elementShouldNotBeVisible(String selector) {
        assertThat(ctx.getPage().locator(selector)).not().isVisible();
    }

    @Then("the element {string} should contain text {string}")
    public void elementShouldContainText(String selector, String text) {
        assertThat(ctx.getPage().locator(selector)).containsText(text);
    }

    @Then("the element {string} should have text {string}")
    public void elementShouldHaveText(String selector, String text) {
        assertThat(ctx.getPage().locator(selector)).hasText(text);
    }

    // ---- Generic click step ------------------------------------------------------------------------------------------------

    @When("I click on {string}")
    public void iClickOn(String selector) {
        ctx.getPage().locator(selector).click();
    }

    @When("I click the button with text {string}")
    public void iClickButtonWithText(String text) {
        ctx.getPage().getByRole(
            com.microsoft.playwright.options.AriaRole.BUTTON,
            new com.microsoft.playwright.Page.GetByRoleOptions().setName(text)
        ).click();
    }

    // ---- Screenshot step ------------------------------------------------------------------------------------------------------

    @When("I take a screenshot named {string}")
    public void iTakeScreenshot(String name) {
        ctx.getLoginPage().screenshot(name);
    }
}
