package com.example.playwright.Tests;

import com.microsoft.playwright.*;
import org.junit.jupiter.api.*;

import java.net.NetworkInterface;
import java.nio.file.Paths;

public class BaseTest {

    private static Playwright playwright;
    private static Browser browser;
    private static BrowserContext browserContext;
    public static Page page;

    @BeforeAll
    public static void setUpBrowser() {
        // This method can be used to set up any preconditions before each test
        // For example, initializing Playwright or configuring browser options
        playwright = Playwright.create();
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(false)); // Set to false if you want to see the browser or true for headless mode
        browserContext = browser.newContext();
        playwright.selectors().setTestIdAttribute("data-test");
    }

    @BeforeEach
    public void setUp() {
        // This method can be used to set up any preconditions before each test
        // For example, navigating to a specific URL or resetting the state
        if (page == null) {
            page = browserContext.newPage();
        }
        page.navigate("https://practicesoftwaretesting.com");
        page.waitForCondition(() -> page.getByTestId("product-name").count() > 0);
    }

    //    @BeforeEach
//    void setupTrace() {
//        // Start tracing before each test
//        browserContext.tracing().start(new Tracing.StartOptions()
//                .setScreenshots(true)
//                .setSnapshots(true)
//                .setSources(true));
//    }
//
//    @AfterEach
//    void stopTrace(TestInfo testInfo) {
//      String traceName = testInfo.getDisplayName();
//        // Stop tracing after each test and export it into a zip archive
//        browserContext.tracing().stop(new Tracing.StopOptions()
//                .setPath(Paths.get("trace-"+traceName+".zip")));
//    }

    @AfterEach
    public void cleanUp() {
        // This method can be used to clean up after each test
        // For example, closing the page or resetting the state
        if (page != null) {
            page.close();
        }
    }
    @AfterAll
    public static void tearDown() {
        // This method can be used to clean up after each test
        // For example, closing the browser or Playwright instance
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }

    protected void takeScreenshot(String fileName) {
        if (page != null) {
            page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get(fileName)));
        }
    }
}
