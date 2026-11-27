
package com.frugaltesting.automation;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.WaitForSelectorState;
import java.util.concurrent.atomic.AtomicInteger;

public class AutomationTest {

    // 1. Dynamic State Guardian
   
public static void waitForDashboardSync(Page page) {

    System.out.println("Waiting for dashboard synchronization...");

    page.waitForFunction(
        "() => {" +
        " const status = document.querySelector('#sync-status');" +
        " const bars = document.querySelectorAll('#transaction-chart .bar');" +
        " return status && " +
        " status.getAttribute('data-state-sync') === 'synced' && " +
        " bars.length === 4 && " +
        " Array.from(bars).every(bar => bar.offsetWidth > 0);" +
        "}",
        null,
        new Page.WaitForFunctionOptions().setTimeout(15000)
    );

    System.out.println("Dashboard synchronization completed!");
}


    // 2. Triple-click with retry and backoff
    public static void clickWithRetry(Page page) {

        int maxAttempts = 3;
        int backoff = 50;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {

            try {
                System.out.println("Click attempt: " + attempt);

                // Controlled failure for retry demonstration
                if (attempt == 1) {
                    System.out.println("Simulating temporary interruption...");

                    throw new PlaywrightException(
                        "Simulated transient click interruption"
                    );
                }

                Locator firstBar =
                    page.locator("#transaction-chart .bar").first();

                firstBar.click(
                    new Locator.ClickOptions()
                        .setClickCount(3)
                        .setDelay(30)
                        .setTimeout(2000)
                );

                page.locator("#action-panel").waitFor(
                    new Locator.WaitForOptions()
                        .setState(WaitForSelectorState.VISIBLE)
                );

                System.out.println("Triple-click successful!");
                return;

            } catch (PlaywrightException error) {

                System.out.println(
                    "Interaction failed: " + error.getMessage()
                );

                if (attempt == maxAttempts) {
                    throw new RuntimeException(
                        "Circuit breaker opened: maximum retries reached.",
                        error
                    );
                }

                System.out.println("Retrying after " + backoff + " ms");

                page.waitForTimeout(backoff);
                backoff *= 2;
            }
        }
    }

    public static void main(String[] args) {

        try (Playwright playwright = Playwright.create()) {

            Browser browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                    .setHeadless(false)
            );

            Page page = browser.newPage();

            // 3. Browser-level WebSocket interception
            AtomicInteger receivedFrames = new AtomicInteger(0);
            AtomicInteger droppedFrames = new AtomicInteger(0);

            page.routeWebSocket(
                (String url) -> url.startsWith("ws://localhost:3000"),
                ws -> {

                    System.out.println(
                        "WebSocket route matched: " + ws.url()
                    );

                    WebSocketRoute server = ws.connectToServer();

                    // Server-to-browser messages
                    server.onMessage(frame -> {

                        int frameNumber =
                            receivedFrames.incrementAndGet();

                        // Drop every fourth intercepted frame
                        if (frameNumber % 4 == 0) {

                            droppedFrames.incrementAndGet();

                            System.out.println(
                                "Browser intercepted and dropped frame: "
                                + frameNumber
                            );

                            return;
                        }

                        System.out.println(
                            "Browser intercepted frame: " + frameNumber
                        );

                        ws.send(frame.text());
                    });
                }
            );

            // 4. Open dashboard
            page.navigate("http://localhost:3000");

            System.out.println(
                "Dashboard Title: " + page.title()
            );

            // 5. Wait for dashboard synchronization
            waitForDashboardSync(page);

            // 6. Triple-click and retry test
            clickWithRetry(page);

            System.out.println("Transaction selected successfully!");

            // 7. Malformed payload test
            System.out.println(
                "Testing malformed transaction payload..."
            );

            page.evaluate(
                "() => testTransaction('0xFF')"
            );

            Locator errorBox = page.locator("#error-message");

            errorBox.waitFor(
                new Locator.WaitForOptions()
                    .setState(WaitForSelectorState.VISIBLE)
            );

            String errorMessage = errorBox.textContent();

            if (!errorMessage.contains("Invalid transaction amount")) {
                throw new AssertionError(
                    "Expected validation error was not displayed"
                );
            }

            System.out.println(
                "Malformed payload rejected successfully!"
            );

            System.out.println("Error message: " + errorMessage);

            // 8. Wait dynamically for WebSocket frames
            System.out.println(
                "Waiting for browser WebSocket frames..."
            );

            long deadline =
                System.nanoTime() + 20_000_000_000L;

            while (
                receivedFrames.get() < 5 &&
                System.nanoTime() < deadline
            ) {
                page.waitForTimeout(100);
            }

            System.out.println(
                "Total intercepted frames: " + receivedFrames.get()
            );

            System.out.println(
                "Total browser-dropped frames: " + droppedFrames.get()
            );

            if (receivedFrames.get() < 5) {
                throw new AssertionError(
                    "Insufficient WebSocket frames intercepted"
                );
            }

            if (droppedFrames.get() == 0) {
                throw new AssertionError(
                    "No browser-level frame drop was observed"
                );
            }

            System.out.println(
                "Browser WebSocket interception verified!"
            );

            System.out.println(
                "Action panel opened successfully!"
            );

            browser.close();
        }
    }
}
