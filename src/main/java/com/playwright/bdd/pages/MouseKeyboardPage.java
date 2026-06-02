package com.playwright.bdd.pages;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.MouseButton;

/**
 * MouseKeyboardPage -- demonstrates MOUSE and KEYBOARD interactions.
 *
 * Target URLs:
 *   https://the-internet.herokuapp.com/hovers          (hover)
 *   https://the-internet.herokuapp.com/drag_and_drop   (drag & drop)
 *   https://the-internet.herokuapp.com/context_menu    (right-click)
 *   https://the-internet.herokuapp.com/key_presses     (keyboard)
 *
 * Concepts covered:
 *  - hover()             -- mouse-over / CSS :hover triggers
 *  - dblclick()          -- double click
 *  - click(MouseButton.RIGHT)  -- right / context menu click
 *  - dragTo()            -- HTML5 drag and drop
 *  - page.mouse.*        -- low-level mouse: move, down, up, wheel
 *  - page.keyboard.*     -- low-level keyboard: type, press, down, up
 *  - press("Ctrl+A")     -- keyboard shortcuts
 *  - focus / blur        -- input focus state
 */
public class MouseKeyboardPage extends BasePage {
    private static final Logger log = LoggerFactory.getLogger(MouseKeyboardPage.class);


    // ---- Locators --------------------------------------------------------------------------------------------------------------------

    private final Locator hoverImages;      // images that reveal text on hover
    private final Locator hoverCaption;     // caption visible after hover
    private final Locator dragSource;       // element to drag
    private final Locator dropTarget;       // element to drop onto
    private final Locator contextMenuArea;  // right-click target area
    private final Locator keyPressResult;   // shows which key was pressed
    private final Locator keyPressInput;    // input that captures key events

    public MouseKeyboardPage(Page page) {
        super(page);

        hoverImages     = page.locator(".figure");
        hoverCaption    = page.locator(".figcaption");
        dragSource      = page.locator("#column-a");
        dropTarget      = page.locator("#column-b");
        contextMenuArea = page.locator("#hot-spot");
        keyPressResult  = page.locator("#result");
        keyPressInput   = page.locator("#target");
    }

    // ---- Navigation ----------------------------------------------------------------------------------------------------------------

    public void openHoversPage()      { navigateTo("/hovers"); }
    public void openDragDropPage()    { navigateTo("/drag_and_drop"); }
    public void openContextMenuPage() { navigateTo("/context_menu"); }
    public void openKeyPressPage()    { navigateTo("/key_presses"); }

    // ---- Hover --------------------------------------------------------------------------------------------------------------------------

    /**
     * Moves the mouse over the Nth figure image (0-based).
     *
     * hover() dispatches a 'mouseover' + 'mouseenter' + 'mousemove' event
     * and auto-scrolls the element into view if needed.
     *
     * Force option: hover(new Locator.HoverOptions().setForce(true))
     *   Use when the element is obscured by another element.
     */
    public void hoverOverImage(int index) {
        log.info("Hovering over image at index: {}", index);
        hoverImages.nth(index).hover();
    }

    /** Returns true if the hover caption for Nth image is visible. */
    public boolean isHoverCaptionVisible(int index) {
        return hoverCaption.nth(index).isVisible();
    }

    /** Returns the text of the hover caption at given index. */
    public String getHoverCaptionText(int index) {
        return hoverCaption.nth(index).innerText().trim();
    }

    // ---- Double click ------------------------------------------------------------------------------------------------------------

    /**
     * Double-clicks an element.
     *
     * dblclick() fires: mousedown, mouseup, click, mousedown, mouseup, click, dblclick
     * Useful for: text selection, inline-edit triggers, canvas tools.
     */
    public void doubleClick(String selector) {
        log.info("Double-clicking: {}", selector);
        page.locator(selector).dblclick();
    }

    // ---- Right-click (context menu) --------------------------------------------------------------------------------

    /**
     * Right-clicks the context menu area to open the browser context menu.
     *
     * Two ways to right-click:
     *   1. locator.click(new Locator.ClickOptions().setButton(MouseButton.RIGHT))
     *   2. page.mouse.click(x, y, new Mouse.ClickOptions().setButton(MouseButton.RIGHT))
     */
    public void rightClick() {
        log.info("Right-clicking context menu area");
        contextMenuArea.click(
            new Locator.ClickOptions().setButton(MouseButton.RIGHT)
        );
    }

    /**
     * Right-click using the low-level Mouse API.
     * Use when you need pixel-precise coordinates (e.g., canvas elements).
     */
    public void rightClickAtCoordinates(double x, double y) {
        page.mouse().click(x, y, new Mouse.ClickOptions().setButton(MouseButton.RIGHT));
    }

    // ---- Drag and Drop ----------------------------------------------------------------------------------------------------------

    /**
     * Drags column A onto column B using Playwright's high-level dragTo().
     *
     * dragTo() performs: mousedown on source → move → mouseup on target.
     * Works with HTML5 drag-and-drop and pointer-event drag-drop.
     */
    public void dragAndDrop() {
        log.info("Dragging column A onto column B");
        dragSource.dragTo(dropTarget);
    }

    /**
     * Low-level drag using individual mouse events.
     * Use this when dragTo() doesn't work (some custom drag libraries need this).
     *
     * Steps: move to source → press down → move to target → release
     */
    public void dragAndDropLowLevel(String sourceSelector, String targetSelector) {
        Locator source = page.locator(sourceSelector);
        Locator target = page.locator(targetSelector);

        // Get centre coordinates of source and target
        var sourceBox = source.boundingBox();
        var targetBox = target.boundingBox();

        double srcX = sourceBox.x + sourceBox.width / 2;
        double srcY = sourceBox.y + sourceBox.height / 2;
        double tgtX = targetBox.x + targetBox.width / 2;
        double tgtY = targetBox.y + targetBox.height / 2;

        // Move to source, hold mouse button down
        page.mouse().move(srcX, srcY);
        page.mouse().down();

        // Simulate smooth drag in multiple steps (helps with some drag libraries)
        int steps = 10;
        for (int i = 1; i <= steps; i++) {
            double x = srcX + (tgtX - srcX) * i / steps;
            double y = srcY + (tgtY - srcY) * i / steps;
            page.mouse().move(x, y);
        }

        // Release at target
        page.mouse().up();
    }

    /** Returns the text of column A header after a drag operation. */
    public String getDragColumnAText() {
        return dragSource.locator("header").innerText().trim();
    }

    /** Returns the text of column B header after a drag operation. */
    public String getDragColumnBText() {
        return dropTarget.locator("header").innerText().trim();
    }

    // ---- Mouse wheel --------------------------------------------------------------------------------------------------------------

    /**
     * Simulates a mouse wheel scroll.
     * deltaY > 0 = scroll down, deltaY < 0 = scroll up.
     */
    public void scrollWheel(double deltaX, double deltaY) {
        page.mouse().wheel(deltaX, deltaY);
    }

    // ---- Keyboard ------------------------------------------------------------------------------------------------------------------

    /**
     * Types into the key-press result input and returns the displayed key name.
     *
     * page.keyboard.type() dispatches: keydown, keypress, input, keyup per character.
     * Fires the full keyboard event sequence (important for JS keypress handlers).
     */
    public void pressKey(String key) {
        log.info("Pressing key: {}", key);
        // /key_presses listens on document.body -- no specific element to focus
        // page.keyboard().press() dispatches the event to the currently focused element
        // or to the document body if nothing is focused
        page.keyboard().press(key);
    }

    /** Returns the result text showing the last pressed key. */
    public String getKeyPressResult() {
        return keyPressResult.innerText().trim();
    }

    /**
     * Types a full string using keyboard.type() -- fires key events per character.
     * Unlike fill(), this respects input masking and JS interceptors.
     */
    public void typeWithKeyboard(String text) {
        page.keyboard().type(text);
    }

    /**
     * Demonstrates keyboard shortcuts.
     *
     * Common shortcuts:
     *   "Control+A"  -- select all
     *   "Control+C"  -- copy
     *   "Control+V"  -- paste
     *   "Meta+A"     -- Cmd+A on macOS (Playwright maps Meta → Cmd)
     *   "Shift+Tab"  -- reverse focus
     *   "Alt+F4"     -- close window (platform dependent)
     */
    public void selectAllText(String selector) {
        page.locator(selector).click();
        page.keyboard().press("Control+A");
    }

    /**
     * Holds a modifier key while clicking -- simulates Shift+Click or Ctrl+Click.
     * Useful for multi-select operations.
     */
    public void shiftClick(String selector) {
        page.locator(selector).click(
            new Locator.ClickOptions().setModifiers(
                java.util.Arrays.asList(
                    com.microsoft.playwright.options.KeyboardModifier.SHIFT
                )
            )
        );
    }

    // ---- Focus / Blur ------------------------------------------------------------------------------------------------------------

    /**
     * Focuses an element programmatically.
     * Useful to trigger CSS :focus styles or test focus-trap components.
     */
    public void focusElement(String selector) {
        page.locator(selector).focus();
    }

    /**
     * Blurs (removes focus from) an element by pressing Tab.
     * There's no direct blur() API; pressing Tab is the most reliable approach.
     */
    public void blurElement() {
        page.keyboard().press("Tab");
    }
}
