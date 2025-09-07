package com.example.playwright.PageObjects;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.Nested;

import java.util.List;

public class SearchComponent {
    private final Page page;

    public SearchComponent(Page page) {
        this.page = page;
    }

    public void searchBy(String keyword) {
        page.waitForResponse("**/products/search?q=" + keyword, () -> {
            page.getByPlaceholder("Search").fill(keyword);
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Search")).click();
        });

    }

    public List<String> productList() {
        return page.getByTestId("product-name").allTextContents();
    }

    public void viewproductdetails(String productName) {
        page.locator(".card").getByText("Combination Pliers").click();
    }
}
