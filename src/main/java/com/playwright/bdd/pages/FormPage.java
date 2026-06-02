package com.playwright.bdd.pages;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.SelectOption;

import java.nio.file.Paths;
import java.util.List;

/**
 * FormPage -- demonstrates FORM interactions.
 *
 * Target URL: https://the-internet.herokuapp.com/inputs  (number input)
 *             and a combined demo page for all form elements.
 *
 * Concepts covered:
 *  - Text input (fill, clear, type)
 *  - Number input (arrow keys)
 *  - Select / dropdown (selectOption by value, label, index)
 *  - Checkbox (check, uncheck, isChecked)
 *  - Radio button (click)
 *  - File upload (setInputFiles)
 *  - Multi-file upload
 *  - Read selected dropdown value
 */
public class FormPage extends BasePage {
    private static final Logger log = LoggerFactory.getLogger(FormPage.class);


    // ---- Locators --------------------------------------------------------------------------------------------------------------------

    private final Locator numberInput;       // <input type="number">
    private final Locator textInput;         // generic text field
    private final Locator dropdown;          // <select>
    private final Locator checkbox;          // <input type="checkbox">
    private final Locator radioButtons;      // <input type="radio"> group
    private final Locator fileUploadInput;   // <input type="file">
    private final Locator fileUploadBtn;     // drag-and-drop zone
    private final Locator uploadedFileName;  // element showing uploaded file name

    public FormPage(Page page) {
        super(page);

        // CSS selector for the number input on /inputs page
        numberInput      = page.locator("input[type='number']");
        textInput        = page.locator("input[type='text']").first();
        dropdown         = page.locator("select");
        // Use :nth-child for specific checkboxes on pages with multiple
        checkbox         = page.locator("input[type='checkbox']").first();
        radioButtons     = page.locator("input[type='radio']");
        fileUploadInput  = page.locator("#file-upload");
        fileUploadBtn    = page.locator("#file-submit");
        uploadedFileName = page.locator("#uploaded-files");
    }

    // ---- Navigation ----------------------------------------------------------------------------------------------------------------

    public void openNumberInputPage() {
        navigateTo("/inputs");
    }

    public void openDropdownPage() {
        navigateTo("/dropdown");
    }

    public void openCheckboxPage() {
        navigateTo("/checkboxes");
    }

    public void openFileUploadPage() {
        navigateTo("/upload");
    }

    // ---- Text / Number input ----------------------------------------------------------------------------------------------

    /**
     * Types a value into a text input.
     *
     * fill() replaces any existing content -- it does NOT append.
     * To clear and retype: locator.clear() then locator.fill()
     */
    public void fillTextInput(String value) {
        textInput.fill(value);
    }

    /**
     * Fills a number input using fill().
     * Playwright accepts numeric strings; the browser enforces the type.
     */
    public void fillNumberInput(String number) {
        numberInput.fill(number);
    }

    /**
     * Increments a number input using the UP ARROW key.
     *
     * press() sends a single key. Accepted values:
     *   "ArrowUp", "ArrowDown", "Enter", "Tab", "Escape",
     *   "Control+A", "Meta+C" (platform-agnostic Ctrl/Cmd)
     */
    public void incrementNumberInput(int times) {
        for (int i = 0; i < times; i++) {
            numberInput.press("ArrowUp");
        }
    }

    /** Decrements the number input value. */
    public void decrementNumberInput(int times) {
        for (int i = 0; i < times; i++) {
            numberInput.press("ArrowDown");
        }
    }

    /** Returns the current value of the number input. */
    public String getNumberInputValue() {
        // inputValue() reads the VALUE attribute / DOM property of form controls
        return numberInput.inputValue();
    }

    /**
     * Clears an input field.
     *
     * Two ways to clear:
     *   locator.clear()            -- sets input value to ""
     *   locator.fill("")           -- equivalent for most inputs
     *   Ctrl+A then Delete         -- keyboard sequence (fires more JS events)
     */
    public void clearInput() {
        numberInput.clear();
    }

    // ---- Dropdown (Select) ------------------------------------------------------------------------------------------------

    /**
     * Selects a dropdown option by its visible label text.
     *
     * selectOption() accepts:
     *   String label     -- matches <option>label</option> text
     *   SelectOption     -- fine-grained by value/label/index
     *   String[] labels  -- multi-select
     */
    public void selectDropdownByLabel(String label) {
        log.info("Selecting dropdown option by label: {}", label);
        dropdown.selectOption(label);
    }

    /**
     * Selects a dropdown option by its value attribute.
     * Useful when the visible label and value differ (e.g. "1" vs "Option 1").
     */
    public void selectDropdownByValue(String value) {
        dropdown.selectOption(new SelectOption().setValue(value));
    }

    /**
     * Selects a dropdown option by its zero-based index.
     */
    public void selectDropdownByIndex(int index) {
        dropdown.selectOption(new SelectOption().setIndex(index));
    }

    /**
     * Returns the currently selected option's visible label.
     * evaluate() runs JS in the browser -- cleaner than parsing innerText.
     */
    public String getSelectedDropdownValue() {
        return (String) page.evaluate(
            "el => el.options[el.selectedIndex].text",
            dropdown.elementHandle()
        );
    }

    // ---- Checkbox --------------------------------------------------------------------------------------------------------------------

    /**
     * Checks a checkbox (ensures it ends up checked regardless of current state).
     * check() is idempotent -- safe to call even if already checked.
     */
    public void checkCheckbox() {
        checkbox.check();
    }

    /**
     * Unchecks a checkbox.
     * uncheck() is idempotent -- safe to call even if already unchecked.
     */
    public void uncheckCheckbox() {
        checkbox.uncheck();
    }

    /**
     * Returns true if the checkbox is currently checked.
     * isChecked() reads the DOM checked property.
     */
    public boolean isCheckboxChecked() {
        return checkbox.isChecked();
    }

    // ---- Radio buttons ----------------------------------------------------------------------------------------------------------

    /**
     * Clicks the radio button at the given 0-based index in the group.
     *
     * nth() selects the Nth element from a locator that matches multiple elements.
     */
    public void selectRadio(int index) {
        radioButtons.nth(index).click();
    }

    /**
     * Checks whether the radio at the given index is selected.
     */
    public boolean isRadioSelected(int index) {
        return radioButtons.nth(index).isChecked();
    }

    // ---- File upload --------------------------------------------------------------------------------------------------------------

    /**
     * Uploads a single file using an <input type="file"> element.
     *
     * setInputFiles() accepts:
     *   Path    -- file path on disk
     *   Path[]  -- multiple files (for multi-select inputs)
     *   FilePayload -- file content as byte[] (for programmatically generated files)
     *
     * Unlike a real user who would open a native file picker dialog,
     * Playwright bypasses the dialog and sets the files directly.
     */
    public void uploadFile(String filePath) {
        log.info("Uploading file: {}", filePath);
        fileUploadInput.setInputFiles(Paths.get(filePath));
    }

    /**
     * Uploads multiple files at once.
     * Requires <input type="file" multiple>.
     */
    public void uploadMultipleFiles(String... filePaths) {
        java.nio.file.Path[] paths = java.util.Arrays.stream(filePaths)
            .map(Paths::get)
            .toArray(java.nio.file.Path[]::new);
        fileUploadInput.setInputFiles(paths);
    }

    /**
     * Submits the file upload form.
     */
    public void submitUpload() {
        fileUploadBtn.click();
    }

    /**
     * Returns the filename shown after upload.
     */
    public String getUploadedFileName() {
        return uploadedFileName.innerText().trim();
    }

    /**
     * Clears selected files from a file input (useful to reset state).
     */
    public void clearFileInput() {
        fileUploadInput.setInputFiles(new java.nio.file.Path[0]);
    }

    // ---- Form-level utilities --------------------------------------------------------------------------------------------

    /**
     * Reads all visible options from a <select> element.
     * Returns a list of option text labels.
     */
    public List<String> getAllDropdownOptions() {
        return dropdown.locator("option").allInnerTexts();
    }
}
