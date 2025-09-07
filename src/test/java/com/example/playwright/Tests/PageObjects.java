package com.example.playwright.Tests;

import com.example.playwright.PageObjects.CartDetails;
import com.example.playwright.PageObjects.NavBar;
import com.example.playwright.PageObjects.ProductDetails;
import com.example.playwright.PageObjects.SearchComponent;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

@UsePlaywright(HeadlessChromeOptions.class)
public class PageObjects {
    Page page;
    SearchComponent search = new SearchComponent(page);
    ProductDetails productDetails = new ProductDetails(page);
    NavBar navBar = new NavBar(page);
    CartDetails cart = new CartDetails(page);

    @Test
    void withPageObjects(Page page){
        navBar.openHomePage();
        search.searchBy("Pliers");

        assertThat(page.locator(".card")).hasCount(4);

        List<String> productnames = search.productList();
        assertTrue(productnames.stream().allMatch(name -> name.contains("Pliers")));

        Locator outOfStockItem = page.locator(".card")
                .filter(new Locator.FilterOptions().setHasText("Out of stock"))
                .getByTestId("product-name");

        assertTrue(outOfStockItem.count() > 0);
        assertThat(outOfStockItem).hasText("Long Nose Pliers");
    }

    @Test
    void endToEndWithPageObjects(Page page){
        navBar.openHomePage();
        search.searchBy("Pliers");
        search.viewproductdetails("Combination Pliers");

        productDetails.increaseQuantity(2);
        productDetails.addToCart();

        navBar.opencart();

        List<CartDetails.CartLineItems> lineItems = cart.getLineItems();
        Assertions.assertThat(lineItems).hasSize(1).first()
                .satisfies(item -> {
                    Assertions.assertThat(item.title()).contains("Combination Pliers");
                    Assertions.assertThat(item.quantity()).isEqualTo(3);
                    Assertions.assertThat(item.total()).isEqualTo(item.quantity() * item.price());
                });
    }

    @Test
    void whenCheckingOutMultipleItems(){
        navBar.openHomePage();
        search.viewproductdetails("Bolt Cutters");
        productDetails.increaseQuantity(2);
        productDetails.addToCart();

        navBar.openHomePage();
        search.viewproductdetails("Slip Joint Pliers");
        productDetails.addToCart();

        navBar.opencart();
        List<CartDetails.CartLineItems> lineItems = cart.getLineItems();
        Assertions.assertThat(lineItems).hasSize(2);
        List<String> productTitles = lineItems.stream().map(CartDetails.CartLineItems::title).toList();
        Assertions.assertThat(productTitles).containsExactlyInAnyOrder("Bolt Cutters", "Slip Joint Pliers");
    }
}

