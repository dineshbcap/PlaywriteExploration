package com.playwright.bdd.pages;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.microsoft.playwright.*;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * DownloadPage -- demonstrates FILE DOWNLOAD handling.
 *
 * Target URL: https://the-internet.herokuapp.com/download
 *
 * Concepts covered:
 *  - page.waitForDownload() -- capture download started by a click
 *  - download.path()        -- get the temporary file path
 *  - download.saveAs()      -- save the file to a specific location
 *  - download.suggestedFilename() -- get the filename from Content-Disposition
 *  - download.cancel()      -- cancel an in-progress download
 *  - context.acceptDownloads(true) -- must be set in context options
 *
 * +------------------------------------------------------------------------------------------------------------------------------------------+
 * |  Download lifecycle                                                 |
 * |                                                                     |
 * |  1. context must have acceptDownloads: true (set in BrowserManager) |
 * |  2. Wrap the click in page.waitForDownload(action)                  |
 * |  3. The Download object gives access to the file before it's saved  |
 * |  4. Call download.saveAs(path) to save to a known location          |
 * |  5. Playwright auto-deletes temp files after the download is closed |
 * +------------------------------------------------------------------------------------------------------------------------------------------+
 */
public class DownloadPage extends BasePage {
    private static final Logger log = LoggerFactory.getLogger(DownloadPage.class);


    private final Locator downloadLinks;   // list of downloadable files
    private Download lastDownload;         // reference to the most recent download

    public DownloadPage(Page page) {
        super(page);
        // Each link on /download is a file to download
        downloadLinks = page.locator("a");
    }

    // ---- Navigation ----------------------------------------------------------------------------------------------------------------

    public void open() {
        navigateTo("/download");
    }

    // ---- Download --------------------------------------------------------------------------------------------------------------------

    /**
     * Clicks the first download link and waits for the download to start.
     *
     * page.waitForDownload(action) is the key pattern:
     *  - The lambda triggers the download
     *  - Returns a Download object once the browser starts receiving data
     *  - Does NOT wait for the download to complete -- it returns on START
     */
    public Download downloadFirstFile() {
        log.info("Starting download of first file");
        lastDownload = page.waitForDownload(() -> downloadLinks.first().click());
        log.info("Download started: {}", lastDownload.suggestedFilename());
        return lastDownload;
    }

    /**
     * Downloads a file by its visible link text.
     *
     * getByText() finds a link with exactly that text content.
     */
    public Download downloadFileByName(String fileName) {
        log.info("Downloading file: {}", fileName);
        lastDownload = page.waitForDownload(
            () -> page.getByText(fileName).click()
        );
        return lastDownload;
    }

    /**
     * Saves the downloaded file to a specific directory with its original name.
     *
     * @param download    the Download object from waitForDownload
     * @param targetDir   directory where the file should be saved
     * @return            the path where the file was saved
     */
    public Path saveDownload(Download download, String targetDir) throws Exception {
        // suggestedFilename() reads from Content-Disposition header
        String filename = download.suggestedFilename();
        Path targetPath = Paths.get(targetDir, filename);

        // saveAs() copies from the Playwright temp directory to targetPath
        download.saveAs(targetPath);
        log.info("File saved to: {}", targetPath);
        return targetPath;
    }

    /**
     * Gets the suggested filename from Content-Disposition header.
     * Falls back to the URL's last path segment if header is absent.
     */
    public String getDownloadedFilename() {
        if (lastDownload == null) throw new IllegalStateException("No download has been started");
        return lastDownload.suggestedFilename();
    }

    /**
     * Gets the temporary path where Playwright stored the downloaded file.
     *
     * This path is only valid for the current Playwright session.
     * Use saveAs() to copy it to a permanent location.
     */
    public Path getDownloadTempPath() throws Exception {
        if (lastDownload == null) throw new IllegalStateException("No download has been started");
        return lastDownload.path();
    }

    /**
     * Reads the downloaded file content as text.
     * Useful for asserting the file contents (e.g., CSV, JSON).
     */
    public String getDownloadedFileContent() throws Exception {
        Path path = getDownloadTempPath();
        return java.nio.file.Files.readString(path);
    }

    /**
     * Cancels an in-progress download.
     * download.cancel() stops the download and cleans up the temp file.
     */
    public void cancelDownload(Download download) {
        download.cancel();
        log.info("Download cancelled");
    }

    /**
     * Returns the count of downloadable links on the page.
     */
    public int getDownloadLinkCount() {
        return downloadLinks.count();
    }
}
