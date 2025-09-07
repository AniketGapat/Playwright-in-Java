package com.example.playwright;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.microsoft.playwright.*;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.HashMap;
import java.util.stream.Stream;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class PlaywrightAPI {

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
    class MockingAPIResponses {

        @Test
        void whenSingleItemIsFound() {

            // API = /products/search?q=Pliers
            page.route("**/products/search?q=Pliers", route -> {
                route.fulfill(
                        new Route.FulfillOptions().setBody(MockSearchResponses.SINGLE_SEARCH_API_RESPONSE)
                );
            });

            page.navigate("https://practicesoftwaretesting.com");
            page.getByPlaceholder("Search").fill("Pliers");
            page.getByPlaceholder("Search").press("Enter");

            assertThat(page.getByTestId("product-name")).hasCount(1);
            assertThat(page.getByTestId("product-name")).hasText("Super Pliers");
        }

        @Test
        void whenNoItemAreFound() {
            page.route("**/products/search?q=Pliers", route -> {
                route.fulfill(
                        new Route.FulfillOptions().setBody(MockSearchResponses.NO_SEARCH_API_RESPONSE)
                );
            });

            page.navigate("https://practicesoftwaretesting.com");
            page.getByPlaceholder("Search").fill("sfgdfsdgh");
            page.getByPlaceholder("Search").press("Enter");

            assertThat(page.getByTestId("product-name")).hasCount(0);
            assertThat(page.getByTestId("search_completed")).hasText("There are no products found.");
        }
    }

    @Nested
    class MakingAPICalls {

        record Product(String name, Double price) {}
        private static APIRequestContext requestContext;

        @BeforeAll
        public static void setupRequestContext() {
            requestContext = playwright.request().newContext(
                    new APIRequest.NewContextOptions()
                            .setBaseURL("https://api.practicesoftwaretesting.com")
                            .setExtraHTTPHeaders(new HashMap<>() {{
                                put("Accept", "application/json");
                            }})
            );
        }

        static Stream<Product> products() {
            APIResponse response = requestContext.get("/products?page=2");
            Assertions.assertThat(response.status()).isEqualTo(200);

            JsonObject jsonObject = new Gson().fromJson(response.text(), JsonObject.class);
            JsonArray data = jsonObject.getAsJsonArray("data");

            return data.asList().stream()
                    .map(jsonElement -> {
                        JsonObject productJson = jsonElement.getAsJsonObject();
                        return new Product(
                                productJson.get("name").getAsString(),
                                productJson.get("price").getAsDouble()
                        );
                    });
        }

        @ParameterizedTest(name= "Checking product {0}")
        @MethodSource("products")
        void checkKnownProduct(Product product) {
            page.getByPlaceholder("Search").fill(product.name);
            page.getByPlaceholder("Search").press("Enter");

            // Check that the product appears with the correct name and price
            Locator productCard = page.locator(".card")
                    .filter(new Locator.FilterOptions()
                            .setHasText(product.name)
                            .setHasText(Double.toString(product.price))
                    );
            assertThat(productCard).isVisible();
        }
    }
}
