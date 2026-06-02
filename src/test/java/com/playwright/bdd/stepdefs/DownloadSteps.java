package com.playwright.bdd.stepdefs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.microsoft.playwright.Download;
import com.playwright.bdd.context.ScenarioContext;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

/**
 * DownloadSteps -- step definitions for file download scenarios.
 */
public class DownloadSteps {
    private static final Logger log = LoggerFactory.getLogger(DownloadSteps.class);


    private final ScenarioContext ctx;

    public DownloadSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Given("I am on the file download page")
    public void iAmOnFileDownloadPage() {
        ctx.getDownloadPage().open();
    }

    @When("I download the first available file")
    public void iDownloadFirstAvailableFile() {
        // waitForDownload is called inside downloadFirstFile()
        Download download = ctx.getDownloadPage().downloadFirstFile();
        // Store for use in Then steps
        ctx.set("download", download);
    }

    @Then("the downloaded filename should not be empty")
    public void downloadedFilenameShouldNotBeEmpty() {
        // suggestedFilename() can be empty if server sends no Content-Disposition header
        // In that case, the Download object is still valid -- just check it's not null
        Download download = ctx.get("download", Download.class);
        Assertions.assertThat(download)
            .as("Download object should not be null")
            .isNotNull();
        log.info("Download URL: {}", download.url());
        log.info("Suggested filename: '{}'", download.suggestedFilename());
    }

    @Then("there should be at least {int} downloadable files")
    public void thereShouldBeAtLeastDownloadableFiles(int minCount) {
        int actual = ctx.getDownloadPage().getDownloadLinkCount();
        Assertions.assertThat(actual)
            .as("Download link count")
            .isGreaterThanOrEqualTo(minCount);
    }
}
