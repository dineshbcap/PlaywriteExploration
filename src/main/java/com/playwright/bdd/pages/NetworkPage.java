package com.playwright.bdd.pages;

import com.microsoft.playwright.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * NetworkPage -- demonstrates NETWORK INTERCEPTION and API MOCKING.
 *
 * Concepts covered:
 *  - page.route()          -- intercept and modify/mock HTTP requests
 *  - route.fulfill()       -- respond with a custom body (mocking)
 *  - route.abort()         -- block a request entirely (images, ads)
 *  - route.resume()        -- pass-through with optional header modification
 *  - page.waitForRequest() -- wait for a specific outbound request
 *  - page.waitForResponse()-- wait for a specific response
 *  - page.onRequest()      -- event listener on every request
 *  - page.onResponse()     -- event listener on every response
 *  - HAR recording         -- record all network traffic to .har file
 *  - HAR playback          -- replay recorded network from .har file
 *
 * Route matching patterns:
 *   Glob:   "**&#47;api/users" -- matches any URL ending in api/users
 *   Regex:  Pattern.compile(".*\\.png$") -- all PNG image URLs
 *   String: "https://example.com/api" -- exact URL match
 */
public class NetworkPage extends BasePage {

    private static final Logger log = LoggerFactory.getLogger(NetworkPage.class);

    // Thread-safe list to collect intercepted request URLs.
    // CopyOnWriteArrayList is safe to iterate while being appended from event listeners.
    private final List<String> capturedRequests = new CopyOnWriteArrayList<>();

    // Stores captured API response bodies for assertion.
    private final List<String> capturedResponseBodies = new CopyOnWriteArrayList<>();

    public NetworkPage(Page page) {
        super(page);
    }

    // ---- Block resources --------------------------------------------------------

    /**
     * Blocks all image requests -- speeds up tests that don't need images.
     *
     * route.abort() terminates the request with a network error.
     * The browser treats it like a failed network request (similar to offline mode).
     */
    public void blockImages() {
        log.info("Setting up route to block all image requests");
        page.route("**/*.{png,jpg,jpeg,gif,svg,webp,ico}", route -> {
            log.debug("Blocking image: {}", route.request().url());
            route.abort();
        });
    }

    /**
     * Blocks requests to a specific URL pattern.
     * Useful to prevent analytics or tracking scripts from firing.
     */
    public void blockUrl(String urlPattern) {
        page.route(urlPattern, route -> {
            log.debug("Blocking request: {}", route.request().url());
            route.abort();
        });
    }

    // ---- Mock API responses -----------------------------------------------------

    /**
     * Mocks a GET API endpoint to return a custom JSON body.
     *
     * route.fulfill() returns a synthetic response without hitting the server:
     *   - status      : HTTP status code
     *   - contentType : shortcuts setting Content-Type header
     *   - body        : response body (string or bytes)
     *
     * Use case: test how the UI handles specific API responses
     * (success, error, empty, edge cases) without backend involvement.
     */
    public void mockApiResponse(String urlPattern, int status, String jsonBody) {
        log.info("Mocking API: {} -> HTTP {}", urlPattern, status);
        page.route(urlPattern, route -> {
            route.fulfill(new Route.FulfillOptions()
                .setStatus(status)
                .setContentType("application/json")
                .setBody(jsonBody)
            );
        });
    }

    /**
     * Mocks an API endpoint to return an error response.
     * Tests error-handling UI paths without causing real backend failures.
     */
    public void mockApiError(String urlPattern, int statusCode, String errorMessage) {
        page.route(urlPattern, route -> {
            route.fulfill(new Route.FulfillOptions()
                .setStatus(statusCode)
                .setContentType("application/json")
                .setBody("{\"error\": \"" + errorMessage + "\"}")
            );
        });
    }

    /**
     * Modifies request headers before forwarding to the server.
     *
     * route.resume() with options passes the request through but
     * allows overriding: headers, URL, method, postData.
     */
    public void addAuthHeader(String urlPattern, String token) {
        log.info("Injecting auth header for: {}", urlPattern);
        page.route(urlPattern, route -> {
            Map<String, String> headers = new java.util.HashMap<>(route.request().headers());
            headers.put("Authorization", "Bearer " + token);
            route.resume(new Route.ResumeOptions().setHeaders(headers));
        });
    }

    /**
     * Delays a response to test loading states (spinners, skeletons).
     * Uses route.resume() after a Thread.sleep to simulate slow network.
     */
    public void simulateSlowNetwork(String urlPattern, int delayMs) {
        page.route(urlPattern, route -> {
            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            route.resume();
        });
    }

    // ---- Capture / observe traffic -----------------------------------------------

    /**
     * Registers a listener to collect all outgoing request URLs.
     * Useful for verifying that analytics events fire or API calls are made.
     *
     * page.onRequest() fires for every request made by the page,
     * including sub-resources (images, scripts, XHR).
     */
    public void startCapturingRequests() {
        capturedRequests.clear();
        page.onRequest(request -> {
            capturedRequests.add(request.url());
            log.debug("Request: {} {}", request.method(), request.url());
        });
    }

    /**
     * Registers a listener to capture response bodies for API calls.
     *
     * page.onResponse() fires for every response received.
     * response.text() reads the body as a string.
     */
    public void startCapturingResponses(String urlPattern) {
        capturedResponseBodies.clear();
        page.onResponse(response -> {
            if (response.url().contains(urlPattern)) {
                try {
                    capturedResponseBodies.add(response.text());
                    log.debug("Captured response for: {}", response.url());
                } catch (Exception e) {
                    log.warn("Could not read response body: {}", e.getMessage());
                }
            }
        });
    }

    public List<String> getCapturedRequests() {
        return new ArrayList<>(capturedRequests);
    }

    public List<String> getCapturedResponseBodies() {
        return new ArrayList<>(capturedResponseBodies);
    }

    public boolean wasRequestMadeMatching(String urlSubstring) {
        return capturedRequests.stream().anyMatch(url -> url.contains(urlSubstring));
    }

    // ---- Wait for specific traffic -----------------------------------------------

    /**
     * Waits for a request matching the URL pattern and performs an action.
     *
     * Pattern: waitForRequest(urlOrPattern, () -> triggerAction())
     * Returns the matched Request object for further assertions.
     */
    public Request waitForRequest(String urlPattern, Runnable action) {
        log.info("Waiting for request matching: {}", urlPattern);
        return page.waitForRequest(urlPattern, action);
    }

    /**
     * Waits for a response matching the URL pattern.
     * Use to confirm API calls complete before asserting UI state.
     */
    public Response waitForResponse(String urlPattern, Runnable action) {
        log.info("Waiting for response matching: {}", urlPattern);
        return page.waitForResponse(urlPattern, action);
    }

    // ---- HAR recording -----------------------------------------------------------

    /**
     * Records all network traffic to a HAR file.
     *
     * HAR (HTTP Archive) is a JSON format that captures all requests and responses.
     * Use: startHarRecording() -> run test -> HAR is saved automatically.
     *
     * HAR can be used to:
     *   - Replay traffic offline (HAR playback)
     *   - Debug network issues
     *   - Share exact network conditions with developers
     */
    public void startHarRecording(String harOutputPath) {
        // RouteFromHAROptions with update=true records requests to a HAR file
        page.context().routeFromHAR(Paths.get(harOutputPath),
            new BrowserContext.RouteFromHAROptions()
                .setUpdate(true)
        );
        log.info("HAR recording started -> {}", harOutputPath);
    }

    /**
     * Replays a previously recorded HAR file.
     * All matching requests are served from the HAR instead of the network.
     * Perfect for offline testing or stable, reproducible network conditions.
     */
    public void replayHar(String harFilePath) {
        page.context().routeFromHAR(Paths.get(harFilePath));
        log.info("HAR playback configured from: {}", harFilePath);
    }

    // ---- Remove routes -----------------------------------------------------------

    /**
     * Removes all route handlers -- stops all interception.
     * Call this in a cleanup step when routes should not affect subsequent tests.
     */
    public void clearAllRoutes() {
        page.unrouteAll();
        log.info("All route handlers cleared");
    }
}
