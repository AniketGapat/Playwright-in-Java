package com.example.playwright;

import com.google.gson.Gson;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.junit.UsePlaywright;
import com.microsoft.playwright.options.RequestOptions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

@UsePlaywright
public class RegisterUserAPITest {

    private APIRequestContext apiRequestContext;

    @BeforeEach
    void setup(Playwright playwright){
        apiRequestContext = playwright.request().newContext(
                new APIRequest.NewContextOptions()
                        .setBaseURL("https://api.practicesoftwaretesting.com"));
    }

    @AfterEach
    void tearDown(){
        if(apiRequestContext != null){
            apiRequestContext.dispose();
        }
    }
    @Test
    void should_Register_User(){
        MockSearchResponses.User validuser = MockSearchResponses.User.randomUser();

        var response = apiRequestContext.post("/users/register",
                RequestOptions.create()
                        .setHeader("Content-Type", "application/json")
                        .setData(validuser)
        );

        assertThat(response.status()).isEqualTo(201);

        String responseBody = response.text();
        Gson gson = new Gson();
        MockSearchResponses createuser = gson.fromJson(responseBody, MockSearchResponses.class);

    }
}
