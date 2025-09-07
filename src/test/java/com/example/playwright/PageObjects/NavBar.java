package com.example.playwright.PageObjects;

import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Nested;

public class NavBar {
    private final Page page;

    public NavBar(Page page) {
        this.page = page;
    }

    public void openHomePage() {
        page.navigate("https://practicesoftwaretesting.com");
    }

    public void opencart() {
        page.getByTestId("nav-cart").click();
    }
}
