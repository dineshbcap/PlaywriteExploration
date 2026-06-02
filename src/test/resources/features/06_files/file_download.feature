# ─────────────────────────────────────────────────────────────────────────────
# Feature: File Download
#
# Playwright concepts demonstrated:
#   - context.acceptDownloads(true)     : must be set in BrowserContext options
#   - page.waitForDownload(action)      : capture the download event
#   - download.suggestedFilename()      : filename from Content-Disposition header
#   - download.path()                   : temp file path on disk
#   - download.saveAs(path)             : save file to specific location
#   - download.cancel()                 : cancel an in-progress download
#
# Note: acceptDownloads is set to true in BrowserManager.createContext()
# ─────────────────────────────────────────────────────────────────────────────
Feature: File Download Handling
  As a tester
  I want to verify file downloads triggered by the application
  So that I can confirm correct files are delivered

  Background:
    Given I am on the file download page

  @files @download @smoke
  Scenario: Download a file and verify the filename
    # waitForDownload wraps the click that triggers the download
    When I download the first available file
    Then the downloaded filename should not be empty

  @files @download
  Scenario: Verify download link count on the page
    Then there should be at least 1 downloadable files
