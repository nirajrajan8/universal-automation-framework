package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.utils.DataProviderManager;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Map;

public class SampleAPITests extends BaseTest {

    @Test(dataProvider = "jsonDataProvider", dataProviderClass = DataProviderManager.class)
    public void testAPIWithJsonData(Map<String, Object> testData) {
        try {
            logInfo("Starting API test for endpoint: " + testData.get("endpoint"));

            // Set up API request
            Response response = apiManager
                    .setBaseUri((String) testData.get("base_url"))
                    .addHeader("Content-Type", "application/json")
                    .setBody(testData.get("request_body"))
                    .post((String) testData.get("endpoint"));

            // Validate response
            apiManager.validateStatusCode(response, (Integer) testData.get("expected_status"));
            apiManager.validateResponseTime(response, (Long) testData.get("max_response_time"));

            // Extract and validate specific response data
            String responseId = apiManager.extractFromResponse(response, "id", String.class);
            Assert.assertNotNull(responseId, "Response should contain an ID");

            logInfo("API test completed successfully with response ID: " + responseId);

        } catch (Exception e) {
            logError("API test failed", e);
            throw e;
        }
    }

    @Test
    public void testGetUserAPI() {
        try {
            logInfo("Testing GET user API");

            Response response = apiManager
                    .setBaseUri("https://jsonplaceholder.typicode.com")
                    .addHeader("Accept", "application/json")
                    .get("/users/1");

            apiManager.validateStatusCode(response, 200);

            String userName = apiManager.extractFromResponse(response, "name", String.class);
            String userEmail = apiManager.extractFromResponse(response, "email", String.class);

            Assert.assertNotNull(userName, "User name should not be null");
            Assert.assertNotNull(userEmail, "User email should not be null");

            logInfo("GET user API test completed successfully");

        } catch (Exception e) {
            logError("GET user API test failed", e);
            throw e;
        }
    }

    @Test
    public void testCreateUserAPI() {
        try {
            logInfo("Testing POST create user API");

            String requestBody = "{\n" +
                    "  \"name\": \"John Doe\",\n" +
                    "  \"username\": \"johndoe\",\n" +
                    "  \"email\": \"john@example.com\"\n" +
                    "}";

            Response response = apiManager
                    .setBaseUri("https://jsonplaceholder.typicode.com")
                    .setContentType(io.restassured.http.ContentType.JSON)
                    .setBody(requestBody)
                    .post("/users");

            apiManager.validateStatusCode(response, 201);

            String createdUserId = apiManager.extractFromResponse(response, "id", String.class);
            Assert.assertNotNull(createdUserId, "Created user should have an ID");

            logInfo("POST create user API test completed successfully with ID: " + createdUserId);

        } catch (Exception e) {
            logError("POST create user API test failed", e);
            throw e;
        }
    }
}