package com.example.playwright;

import com.microsoft.playwright.*;
import com.microsoft.playwright.junit.UsePlaywright;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class PlaywrightWaitsTest {
    private static Playwright playwright;
    private static Browser browser;
    private static BrowserContext browserContext;
    private static Page page;

    @BeforeAll
    public static void setUpBrowser() {
        // This method can be used to set up any preconditions before each test
        // For example, initializing Playwright or configuring browser options
        playwright = Playwright.create();
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(false)); // Set to false if you want to see the browser or true for headless mode
        browserContext = browser.newContext();
        playwright.selectors().setTestIdAttribute("data-test");
        page = browserContext.newPage();
    }

    @Nested
    class WaitingForState {

        @BeforeEach
        void openHomePage() {
            page.navigate("https://practicesoftwaretesting.com");
            page.waitForSelector("[data-test='product-name']");
        }

        @Test
        void shouldShowAllProductNames() {
            List<String> productNames = page.getByTestId("product-name").allInnerTexts();
            Assertions.assertThat(productNames).contains("Pliers", "Bolt Cutters", "Hammer");
        }

        @Test
        void shouldShowAllProductImages() {
            List<String> productImageTitles = page.locator(".card-img-top").all()
                    .stream().map(img -> img.getAttribute("alt"))
                    .toList();
            Assertions.assertThat(productImageTitles).contains("Pliers", "Bolt Cutters", "Hammer");
        }
    }

    @Nested
    class AutomaticWaits {
        @BeforeEach
        void openHomePage() {
            page.navigate("https://practicesoftwaretesting.com");
        }

        @Test
        void shouldWaitForFilterCheckboxes() {
            var screwdriverFilter = page.getByLabel("Screwdriver");
            screwdriverFilter.check();

            assertThat(screwdriverFilter).isChecked();
        }

        @Test
        void shouldFilterProductsByCategory() {
            page.getByRole(AriaRole.MENUBAR).getByText("Categories").click();
            page.getByRole(AriaRole.MENUBAR).getByText("Power Tools").click();
            page.waitForSelector(".card", new Page.WaitForSelectorOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(2000));
            var filteredProducts = page.getByLabel("product-name").allInnerTexts();
            Assertions.assertThat(filteredProducts).contains("Sheet Sander", "Circular Saw", "Cordless Drill 20V");
        }
    }

    @Nested
    class WaitingForElementsToAppearAndDisappear {
        @BeforeEach
        void openHomePage(){
            page.navigate("https://practicesoftwaretesting.com");
        }

        @Test
        void shouldDisplayToastMessage() {
            page.getByText("Bolt Cutters").click();
            page.getByText("Add to Cart").click();

            // Wait for Toaster Message to Appear
            assertThat(page.getByRole(AriaRole.ALERT)).isVisible();
            assertThat(page.getByRole(AriaRole.ALERT)).hasText("Product added to shopping cart.");

            page.waitForCondition(() -> page.getByRole(AriaRole.ALERT).isHidden());
        }

        @Test
        void shouldUpdateCartItemCount() {
            page.getByText("Bolt Cutters").click();
            page.getByText("Add to Cart").click();

            // Wait for Cart Count to be Updated
            page.waitForCondition(() -> page.getByTestId("cart-quantity").textContent().equals("1"));

            //page.waitForSelector("[data-test='cart-quantity']:has-text('1')");

        }
    }

    @Nested
    class WaitingForApiCalls {

        @Test
        void sortByDescendingPrice() {
            page.navigate("https://practicesoftwaretesting.com");

            //Sort and wair for sorting to happen in api
            page.waitForResponse(
                    "**/products?sort**",
                    new Page.WaitForResponseOptions().setTimeout(6000), // 60 seconds
                    () -> { page.getByTestId("sort").selectOption("Price (High - Low)"); }
            );
            //Find all the prices on the page
            List<Double> prices = page.getByTestId("product-price")
                    .allInnerTexts()
                    .stream().map(price -> Double.parseDouble(price.replace("$", "")))
                    .toList();

            // Assertions to check the prices are in correct order
            Assertions.assertThat(prices).isNotEmpty()
                    .isSortedAccordingTo(Comparator.reverseOrder());
        }
    }

}