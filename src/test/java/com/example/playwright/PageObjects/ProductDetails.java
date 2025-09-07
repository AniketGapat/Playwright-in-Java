package com.example.playwright.PageObjects;

import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Nested;

public class ProductDetails {
    private final Page page;

    public ProductDetails(Page page) {
        this.page = page;
    }

    public void increaseQuantity(int increment) {
        for (int i = 0; i < increment; i++) {
            page.getByTestId("increase-quantity").click();
        }
    }

    public void addToCart() {
        page.getByText("Add to Cart").click();
        page.waitForCondition(() -> page.getByTestId("cart-quantity").textContent().equals("3"));
    }
}
