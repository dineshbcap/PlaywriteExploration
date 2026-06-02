package com.playwright.bdd.context;

import com.microsoft.playwright.Page;
import com.playwright.bdd.config.BrowserManager;
import com.playwright.bdd.pages.*;

/**
 * ScenarioContext -- shared state container injected into step definitions.
 *
 * +------------------------------------------------------------------------------------------------------------------------------------------+
 * |  Cucumber Dependency Injection with PicoContainer                   |
 * |                                                                     |
 * |  Problem: Step definitions are split across multiple Java classes.  |
 * |  Each step class needs access to the same Page and Page Objects.    |
 * |                                                                     |
 * |  Solution: Create one ScenarioContext class and inject it into      |
 * |  every step class via constructor injection.                        |
 * |                                                                     |
 * |  PicoContainer (cucumber-picocontainer) handles the injection:      |
 * |   1. Creates ONE instance of ScenarioContext per scenario           |
 * |   2. Passes the SAME instance to all step classes in the scenario   |
 * |   3. All steps share the same Page object → same browser session    |
 * +------------------------------------------------------------------------------------------------------------------------------------------+
 *
 * How to use:
 *   public class MySteps {
 *     private final ScenarioContext ctx;
 *
 *     // PicoContainer calls this constructor automatically
 *     public MySteps(ScenarioContext ctx) { this.ctx = ctx; }
 *
 *     @When("I click login")
 *     public void iClickLogin() {
 *       ctx.getLoginPage().clickLogin();
 *     }
 *   }
 */
public class ScenarioContext {

    // ---- Page object instances ------------------------------------------------------------------------------------------

    /**
     * All page objects are created lazily on first access.
     * They all receive the same Page instance (the one initialized in @Before).
     */
    private LoginPage loginPage;
    private FormPage formPage;
    private MouseKeyboardPage mouseKeyboardPage;
    private DialogsPage dialogsPage;
    private FramesPage framesPage;
    private MultiTabPage multiTabPage;
    private NetworkPage networkPage;
    private StoragePage storagePage;
    private WaitPage waitPage;
    private DownloadPage downloadPage;

    // ---- Scenario-level data ----------------------------------------------------------------------------------------------

    /**
     * A generic key-value store for passing data between steps.
     *
     * Example: Step 1 stores a generated username → Step 3 verifies it.
     *   ctx.set("generatedUsername", username);
     *   String u = ctx.get("generatedUsername", String.class);
     */
    private final java.util.Map<String, Object> scenarioData = new java.util.HashMap<>();

    // ---- Page object accessors (lazy init) ------------------------------------------------------------------

    /**
     * Returns the raw Playwright Page.
     * Step definitions can use this for one-off operations that don't
     * belong in a Page Object.
     */
    public Page getPage() {
        return BrowserManager.getPage();
    }

    public LoginPage getLoginPage() {
        if (loginPage == null) loginPage = new LoginPage(getPage());
        return loginPage;
    }

    public FormPage getFormPage() {
        if (formPage == null) formPage = new FormPage(getPage());
        return formPage;
    }

    public MouseKeyboardPage getMouseKeyboardPage() {
        if (mouseKeyboardPage == null) mouseKeyboardPage = new MouseKeyboardPage(getPage());
        return mouseKeyboardPage;
    }

    public DialogsPage getDialogsPage() {
        if (dialogsPage == null) dialogsPage = new DialogsPage(getPage());
        return dialogsPage;
    }

    public FramesPage getFramesPage() {
        if (framesPage == null) framesPage = new FramesPage(getPage());
        return framesPage;
    }

    public MultiTabPage getMultiTabPage() {
        if (multiTabPage == null) multiTabPage = new MultiTabPage(getPage());
        return multiTabPage;
    }

    public NetworkPage getNetworkPage() {
        if (networkPage == null) networkPage = new NetworkPage(getPage());
        return networkPage;
    }

    public StoragePage getStoragePage() {
        if (storagePage == null) storagePage = new StoragePage(getPage());
        return storagePage;
    }

    public WaitPage getWaitPage() {
        if (waitPage == null) waitPage = new WaitPage(getPage());
        return waitPage;
    }

    public DownloadPage getDownloadPage() {
        if (downloadPage == null) downloadPage = new DownloadPage(getPage());
        return downloadPage;
    }

    // ---- Data store ----------------------------------------------------------------------------------------------------------------

    /** Stores a value to share between steps within the same scenario. */
    public void set(String key, Object value) {
        scenarioData.put(key, value);
    }

    /**
     * Retrieves a stored value, casting to the expected type.
     *
     * @throws ClassCastException if the stored type doesn't match
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> type) {
        return type.cast(scenarioData.get(key));
    }

    /** Returns true if the given key has been stored. */
    public boolean has(String key) {
        return scenarioData.containsKey(key);
    }
}
