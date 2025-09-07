package com.example.playwright.PageObjects;

import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Nested;

import java.util.List;

public class CartDetails {
    private final Page page;

    public record CartLineItems(String title, int quantity, double price, double total) {
    }

    public CartDetails(Page page) {
        this.page = page;
    }

    public List<CartDetails.CartLineItems> getLineItems() {
        page.locator("app-cart tbody tr").first().waitFor();
        return page.locator("app-cart tbody tr").all().stream()
                .map(row -> {
                    String title = row.getByTestId("product-title").innerText();
                    int quantity = Integer.parseInt(row.getByTestId("product-quantity").inputValue());
                    double price = Double.parseDouble(row.getByTestId("product-price").innerText().replace("$", ""));
                    double total = Double.parseDouble(row.getByTestId("line-price").innerText().replace("$", ""));
                    return new CartDetails.CartLineItems(title, quantity, price, total);
                }).toList();
    }
}
