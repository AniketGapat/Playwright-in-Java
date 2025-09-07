package com.example.playwright.Tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.*;

import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class PlaywrightTest extends BaseTest {

    @Test
    public void shouldShowThePageTitle() {
        String title = page.title();
        System.out.println(title);
        assertTrue(title.contains("Practice Software Testing"));

    }

    @Test
    public void shouldSearchByKeyword() throws InterruptedException {
        page.locator("[placeholder='Search']").fill("Pliers");
        page.locator("button:has-text('Search ')").click();
        //Thread.sleep(2000);
        page.waitForLoadState(LoadState.NETWORKIDLE);
        int matchingSearchResults = page.locator(".card").count();
        System.out.println(matchingSearchResults);
        assertTrue(matchingSearchResults > 0);

    }

    @Test
    void whenNoItemAreFound() {
        page.getByPlaceholder("Search").fill("sfgdfsdgh");
        page.getByPlaceholder("Search").press("Enter");

        assertThat(page.getByTestId("product-name")).hasCount(0);
        assertThat(page.getByTestId("search_completed")).hasText("There are no products found.");
    }

    @Test
    void searchForOutOfStockPliers(){
        page.getByPlaceholder("Search").fill("Pliers");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Search")).click();


        assertThat(page.locator(".card")).hasCount(4);

        List<String> productNames = page.getByTestId("product-name").allTextContents();
        assertTrue(productNames.stream().allMatch(name -> name.contains("Pliers")));

        Locator outOfStockItem = page.locator(".card")
                .filter(new Locator.FilterOptions().setHasText("Out of stock"))
                .getByTestId("product-name");

        assertTrue(outOfStockItem.count() > 0);
        assertThat(outOfStockItem).hasText("Long Nose Pliers");
    }

    @Test
    void allProductPriceShouldHaveCorrectValues(){
        List<Double> prices = page.getByTestId("product-price")
                .allInnerTexts()
                .stream().map(price -> Double.parseDouble(price.replace("$", "")))
                .toList();
        Assertions.assertThat(prices).isNotEmpty()
                .allMatch(price -> price >0)
                .doesNotContain(0.0)
                .allMatch(price -> price <1000)
                .allSatisfy(price -> Assertions.assertThat(price).isGreaterThan(0.0).isLessThan(1000.0));
    }

    @Test
    void shouldSortInAlphabeticalOrder(){
        page.getByLabel("Sort").selectOption("Name (A - Z)");
        page.waitForLoadState(LoadState.NETWORKIDLE);
        List<String> productNames = page.getByTestId("product-name").allTextContents();
        Assertions.assertThat(productNames).isSortedAccordingTo(String.CASE_INSENSITIVE_ORDER);
    }

    @Test
    void shouldSortInReverseOrder(){
        page.getByLabel("Sort").selectOption("Name (Z - A)");
        page.waitForLoadState(LoadState.NETWORKIDLE);
        List<String> productNames = page.getByTestId("product-name").allTextContents();
        //Assertions.assertThat(productNames).isSortedAccordingTo(Comparator.reverseOrder());
        Assertions.assertThat(productNames).isSortedAccordingTo(String.CASE_INSENSITIVE_ORDER.reversed());
    }
}