package com.playwright.bdd.pages;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;

/**
 * LoginPage -- demonstrates BASIC element interactions.
 *
 * Target URL: https://the-internet.herokuapp.com/login
 *
 * Concepts covered:
 *  - Locator strategies: CSS, getByLabel, getByRole
 *  - fill()  -- clears then types into an input
 *  - click() -- triggers a button click
 *  - textContent() / innerText() -- read visible text
 *  - isVisible() -- check element presence
 */
public class LoginPage extends BasePage {
    private static final Logger log = LoggerFactory.getLogger(LoginPage.class);


    // ---- Locators ------------------------------------------------------------------------------------------------------------------
    //
    // Best practice: prefer user-facing locators (getByRole, getByLabel)
    // over CSS/XPath -- they survive minor HTML changes and are self-documenting.

    /** Username input -- located by its <label> text (most resilient). */
    private final Locator usernameInput;

    /** Password input -- located by its <label> text. */
    private final Locator passwordInput;

    /**
     * Submit button -- located by ARIA role + name.
     * AriaRole.BUTTON with name "Login" matches <button>Login</button>
     * and <input type="submit" value="Login">.
     */
    private final Locator loginButton;

    /** Success message banner shown after a valid login. */
    private final Locator successMessage;

    /** Error message banner shown after an invalid login. */
    private final Locator errorMessage;

    /** Logout button -- only present after login. */
    private final Locator logoutButton;

    // ---- Constructor --------------------------------------------------------------------------------------------------------------

    public LoginPage(Page page) {
        super(page);

        // Initialise all locators here -- they are LAZY, no DOM query happens yet
        usernameInput  = page.getByLabel("Username");
        passwordInput  = page.getByLabel("Password");
        loginButton    = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login"));
        successMessage = page.locator(".flash.success");
        errorMessage   = page.locator(".flash.error");
        logoutButton   = page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Logout"));
    }

    // ---- Page actions ------------------------------------------------------------------------------------------------------------

    /** Navigates to the login page. */
    public void open() {
        navigateTo("/login");
    }

    /**
     * Types into the username field.
     *
     * fill() vs type():
     *   fill()  -- instantly sets the field value (best for most inputs)
     *   type()  -- simulates key-by-key typing (use for inputs with JS listeners)
     *   pressSequentially() -- like type() but fires keydown/keyup per char
     */
    public void enterUsername(String username) {
        log.info("Entering username: {}", username);
        usernameInput.fill(username);
    }

    /** Types into the password field. */
    public void enterPassword(String password) {
        log.info("Entering password");
        passwordInput.fill(password);
    }

    /**
     * Clicks the Login button.
     *
     * Playwright auto-waits for the element to be:
     *  - Attached to DOM
     *  - Visible
     *  - Stable (not animating)
     *  - Enabled (not disabled attribute)
     *  - Not obscured by another element
     */
    public void clickLogin() {
        log.info("Clicking Login button");
        loginButton.click();
    }

    /**
     * Convenience: fill credentials and submit in one step.
     * Used by scenarios that don't need to test the individual input steps.
     */
    public void loginWith(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    /** Clicks the Logout link. */
    public void logout() {
        logoutButton.click();
    }

    // ---- Page state queries ------------------------------------------------------------------------------------------------

    /** Returns true if the success flash message is visible. */
    public boolean isLoginSuccessful() {
        return successMessage.isVisible();
    }

    /** Returns true if the error flash message is visible. */
    public boolean isLoginFailed() {
        return errorMessage.isVisible();
    }

    /**
     * Returns the text content of the flash message (success or error).
     * textContent() returns all text including hidden child elements.
     * innerText() returns only the rendered visible text -- use this for display assertions.
     */
    public String getFlashMessage() {
        if (successMessage.isVisible()) {
            return successMessage.innerText().trim();
        }
        if (errorMessage.isVisible()) {
            return errorMessage.innerText().trim();
        }
        return "";
    }

    /**
     * Checks if the Logout button is present -- confirms the user is logged in.
     * isVisible() returns false if the element doesn't exist OR is hidden.
     */
    public boolean isLoggedIn() {
        return logoutButton.isVisible();
    }
}
