package com.playwright.bdd.pages;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.microsoft.playwright.*;

/**
 * FramesPage -- demonstrates working with IFRAMES and nested frames.
 *
 * Target URL: https://the-internet.herokuapp.com/iframe
 *
 * Concepts covered:
 *  - page.frame()     -- get a named frame
 *  - page.frameLocator() -- modern locator-based frame access (recommended)
 *  - Nested frames    -- frame within a frame
 *  - frameLocator.locator() -- interact inside frame
 *  - Wait for frame content to load
 *
 * +------------------------------------------------------------------------------------------------------------------------------------+
 * |  Frames vs FrameLocator                                          |
 * |                                                                  |
 * |  page.frame(name)          -- imperative, returns Frame object    |
 * |  page.frameLocator(css)    -- locator-based, recommended approach |
 * |                                                                  |
 * |  FrameLocator is preferred because:                              |
 * |   - Chains naturally with locator() for element access           |
 * |   - Works with all Playwright auto-waits                         |
 * |   - Same API whether frame is <iframe> or <frame>               |
 * +------------------------------------------------------------------------------------------------------------------------------------+
 */
public class FramesPage extends BasePage {
    private static final Logger log = LoggerFactory.getLogger(FramesPage.class);


    // ---- Frame locators --------------------------------------------------------------------------------------------------------

    /**
     * FrameLocator points to the TinyMCE iframe on /iframe.
     * The CSS selector targets the <iframe> element itself.
     * Elements inside the frame are accessed via .locator() on the FrameLocator.
     */
    private final FrameLocator iframeLocator;

    /** The editable area inside the TinyMCE iframe. */
    private final Locator iframeBody;

    public FramesPage(Page page) {
        super(page);

        // CSS selector that identifies the iframe element on the page
        iframeLocator = page.frameLocator("#mce_0_ifr");

        // .locator() scoped inside the iframe -- won't accidentally match outside
        iframeBody    = iframeLocator.locator("#tinymce");
    }

    // ---- Navigation ----------------------------------------------------------------------------------------------------------------

    public void open() {
        navigateTo("/iframe");
    }

    // ---- Frame interactions ------------------------------------------------------------------------------------------------

    /**
     * Reads the text content inside the iframe's editable body.
     * innerText() returns visible rendered text.
     */
    public String getIframeText() {
        return iframeBody.innerText().trim();
    }

    /**
     * Clears and types new text into the iframe body.
     *
     * Steps:
     *   1. Click to focus the contentEditable <body> inside iframe
     *   2. Select all existing text with Ctrl+A
     *   3. Type replacement text
     */
    public void setIframeText(String text) {
        log.info("Setting iframe body text: {}", text);
        // fill() on a contentEditable element clears existing content and sets new value
        iframeBody.fill(text);
    }

    /**
     * Fills the iframe body using fill() on the FrameLocator-scoped locator.
     * Works for contentEditable elements in some cases.
     */
    public void fillIframeText(String text) {
        iframeBody.fill(text);
    }

    // ---- Named frame access ------------------------------------------------------------------------------------------------

    /**
     * Accesses a frame by its name attribute: <iframe name="myFrame">
     *
     * page.frame(name) returns null if no frame with that name exists.
     * This approach is less reliable than frameLocator() -- prefer frameLocator.
     */
    public Frame getFrameByName(String name) {
        Frame frame = page.frame(name);
        if (frame == null) {
            log.warn("No frame found with name: {}", name);
        }
        return frame;
    }

    /**
     * Accesses a frame by URL pattern (useful when frames load external URLs).
     * Returns the first frame whose URL contains the given substring.
     */
    public Frame getFrameByUrl(String urlSubstring) {
        return page.frames().stream()
            .filter(f -> f.url().contains(urlSubstring))
            .findFirst()
            .orElse(null);
    }

    /**
     * Returns all Frame objects in the page (main frame + all iframes).
     * Useful to enumerate or debug frame structure.
     */
    public int getFrameCount() {
        return page.frames().size();
    }

    // ---- Nested frame access ----------------------------------------------------------------------------------------------

    /**
     * Accesses an element inside a nested frame (frame within a frame).
     *
     * Chain frameLocator() calls:
     *   page.frameLocator("#outerFrame").frameLocator("#innerFrame").locator(...)
     */
    public FrameLocator getNestedFrame(String outerSelector, String innerSelector) {
        return page.frameLocator(outerSelector).frameLocator(innerSelector);
    }

    // ---- Frame with dynamic content --------------------------------------------------------------------------------

    /**
     * Waits for the iframe to load by waiting for a known element inside it.
     * Playwright auto-waits, but explicit waiting helps with slow-loading frames.
     */
    public void waitForIframeContent() {
        iframeBody.waitFor();
    }

    /**
     * Executes JavaScript inside a named frame.
     * Useful to manipulate frame DOM directly.
     */
    public Object executeInFrame(String frameName, String script) {
        Frame frame = page.frame(frameName);
        if (frame == null) throw new IllegalArgumentException("Frame not found: " + frameName);
        return frame.evaluate(script);
    }
}
