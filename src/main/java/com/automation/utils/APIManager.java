package com.automation.utils;

import com.automation.exceptions.AutomationException;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;

public class APIManager {

    private static final Logger logger = LogManager.getLogger(APIManager.class);
    private RequestSpecification requestSpec;

    public APIManager() {
        this.requestSpec = RestAssured.given();
        logger.info("APIManager initialized");
    }

    /**
     * Set base URI for API requests
     */
    public APIManager setBaseUri(String baseUri) {
        try {
            RestAssured.baseURI = baseUri;
            logger.info("Base URI set to: " + baseUri);
            return this;
        } catch (Exception e) {
            logger.error("Failed to set base URI: " + baseUri, e);
            throw new AutomationException("Failed to set base URI", e);
        }
    }

    /**
     * Set base path for API requests
     */
    public APIManager setBasePath(String basePath) {
        try {
            RestAssured.basePath = basePath;
            logger.info("Base path set to: " + basePath);
            return this;
        } catch (Exception e) {
            logger.error("Failed to set base path: " + basePath, e);
            throw new AutomationException("Failed to set base path", e);
        }
    }

    /**
     * Set port for API requests
     */
    public APIManager setPort(int port) {
        try {
            RestAssured.port = port;
            logger.info("Port set to: " + port);
            return this;
        } catch (Exception e) {
            logger.error("Failed to set port: " + port, e);
            throw new AutomationException("Failed to set port", e);
        }
    }

    /**
     * Add header to request
     */
    public APIManager addHeader(String key, String value) {
        try {
            requestSpec = requestSpec.header(key, value);
            logger.debug("Added header: {} = {}", key, value);
            return this;
        } catch (Exception e) {
            logger.error("Failed to add header: {} = {}", key, value, e);
            throw new AutomationException("Failed to add header", e);
        }
    }

    /**
     * Add multiple headers to request
     */
    public APIManager addHeaders(Map<String, String> headers) {
        try {
            requestSpec = requestSpec.headers(headers);
            logger.debug("Added {} headers", headers.size());
            return this;
        } catch (Exception e) {
            logger.error("Failed to add headers", e);
            throw new AutomationException("Failed to add headers", e);
        }
    }

    /**
     * Set content type
     */
    public APIManager setContentType(ContentType contentType) {
        try {
            requestSpec = requestSpec.contentType(contentType);
            logger.debug("Content type set to: " + contentType);
            return this;
        } catch (Exception e) {
            logger.error("Failed to set content type: " + contentType, e);
            throw new AutomationException("Failed to set content type", e);
        }
    }

    /**
     * Add query parameter
     */
    public APIManager addQueryParam(String key, Object value) {
        try {
            requestSpec = requestSpec.queryParam(key, value);
            logger.debug("Added query parameter: {} = {}", key, value);
            return this;
        } catch (Exception e) {
            logger.error("Failed to add query parameter: {} = {}", key, value, e);
            throw new AutomationException("Failed to add query parameter", e);
        }
    }

    /**
     * Add multiple query parameters
     */
    public APIManager addQueryParams(Map<String, Object> queryParams) {
        try {
            requestSpec = requestSpec.queryParams(queryParams);
            logger.debug("Added {} query parameters", queryParams.size());
            return this;
        } catch (Exception e) {
            logger.error("Failed to add query parameters", e);
            throw new AutomationException("Failed to add query parameters", e);
        }
    }

    /**
     * Add path parameter
     */
    public APIManager addPathParam(String key, Object value) {
        try {
            requestSpec = requestSpec.pathParam(key, value);
            logger.debug("Added path parameter: {} = {}", key, value);
            return this;
        } catch (Exception e) {
            logger.error("Failed to add path parameter: {} = {}", key, value, e);
            throw new AutomationException("Failed to add path parameter", e);
        }
    }

    /**
     * Set request body as string
     */
    public APIManager setBody(String body) {
        try {
            requestSpec = requestSpec.body(body);
            logger.debug("Request body set");
            return this;
        } catch (Exception e) {
            logger.error("Failed to set request body", e);
            throw new AutomationException("Failed to set request body", e);
        }
    }

    /**
     * Set request body as object (will be serialized to JSON)
     */
    public APIManager setBody(Object body) {
        try {
            requestSpec = requestSpec.body(body);
            logger.debug("Request body set from object");
            return this;
        } catch (Exception e) {
            logger.error("Failed to set request body from object", e);
            throw new AutomationException("Failed to set request body", e);
        }
    }

    /**
     * Set authentication - Basic Auth
     */
    public APIManager setBasicAuth(String username, String password) {
        try {
            requestSpec = requestSpec.auth().basic(username, password);
            logger.debug("Basic authentication set for user: " + username);
            return this;
        } catch (Exception e) {
            logger.error("Failed to set basic authentication", e);
            throw new AutomationException("Failed to set basic authentication", e);
        }
    }

    /**
     * Set authentication - Bearer Token
     */
    public APIManager setBearerToken(String token) {
        try {
            requestSpec = requestSpec.auth().oauth2(token);
            logger.debug("Bearer token authentication set");
            return this;
        } catch (Exception e) {
            logger.error("Failed to set bearer token", e);
            throw new AutomationException("Failed to set bearer token", e);
        }
    }

    /**
     * Execute GET request
     */
    public Response get(String endpoint) {
        try {
            Response response = requestSpec.when().get(endpoint);
            logResponse("GET", endpoint, response);
            resetRequestSpec();
            return response;
        } catch (Exception e) {
            logger.error("GET request failed for endpoint: " + endpoint, e);
            throw new AutomationException("GET request failed", e);
        }
    }

    /**
     * Execute POST request
     */
    public Response post(String endpoint) {
        try {
            Response response = requestSpec.when().post(endpoint);
            logResponse("POST", endpoint, response);
            resetRequestSpec();
            return response;
        } catch (Exception e) {
            logger.error("POST request failed for endpoint: " + endpoint, e);
            throw new AutomationException("POST request failed", e);
        }
    }

    /**
     * Execute PUT request
     */
    public Response put(String endpoint) {
        try {
            Response response = requestSpec.when().put(endpoint);
            logResponse("PUT", endpoint, response);
            resetRequestSpec();
            return response;
        } catch (Exception e) {
            logger.error("PUT request failed for endpoint: " + endpoint, e);
            throw new AutomationException("PUT request failed", e);
        }
    }

    /**
     * Execute PATCH request
     */
    public Response patch(String endpoint) {
        try {
            Response response = requestSpec.when().patch(endpoint);
            logResponse("PATCH", endpoint, response);
            resetRequestSpec();
            return response;
        } catch (Exception e) {
            logger.error("PATCH request failed for endpoint: " + endpoint, e);
            throw new AutomationException("PATCH request failed", e);
        }
    }

    /**
     * Execute DELETE request
     */
    public Response delete(String endpoint) {
        try {
            Response response = requestSpec.when().delete(endpoint);
            logResponse("DELETE", endpoint, response);
            resetRequestSpec();
            return response;
        } catch (Exception e) {
            logger.error("DELETE request failed for endpoint: " + endpoint, e);
            throw new AutomationException("DELETE request failed", e);
        }
    }

    /**
     * Validate response status code
     */
    public APIManager validateStatusCode(Response response, int expectedStatusCode) {
        try {
            int actualStatusCode = response.getStatusCode();
            if (actualStatusCode != expectedStatusCode) {
                throw new AutomationException(
                        String.format("Status code mismatch. Expected: %d, Actual: %d",
                                expectedStatusCode, actualStatusCode));
            }
            logger.debug("Status code validation passed: " + expectedStatusCode);
            return this;
        } catch (Exception e) {
            logger.error("Status code validation failed", e);
            throw new AutomationException("Status code validation failed", e);
        }
    }

    /**
     * Validate response time
     */
    public APIManager validateResponseTime(Response response, long maxResponseTimeMs) {
        try {
            long actualResponseTime = response.getTime();
            if (actualResponseTime > maxResponseTimeMs) {
                throw new AutomationException(
                        String.format("Response time exceeded. Expected: %d ms, Actual: %d ms",
                                maxResponseTimeMs, actualResponseTime));
            }
            logger.debug("Response time validation passed: {} ms", actualResponseTime);
            return this;
        } catch (Exception e) {
            logger.error("Response time validation failed", e);
            throw new AutomationException("Response time validation failed", e);
        }
    }

    /**
     * Validate response contains specific text
     */
    public APIManager validateResponseContains(Response response, String expectedText) {
        try {
            String responseBody = response.getBody().asString();
            if (!responseBody.contains(expectedText)) {
                throw new AutomationException("Response does not contain expected text: " + expectedText);
            }
            logger.debug("Response content validation passed");
            return this;
        } catch (Exception e) {
            logger.error("Response content validation failed", e);
            throw new AutomationException("Response content validation failed", e);
        }
    }

    /**
     * Extract value from JSON response using JSONPath
     */
    public <T> T extractFromResponse(Response response, String jsonPath, Class<T> type) {
        try {
            T value = response.jsonPath().getObject(jsonPath, type);
            logger.debug("Successfully extracted value from JSONPath: " + jsonPath);
            return value;
        } catch (Exception e) {
            logger.error("Failed to extract value from JSONPath: " + jsonPath, e);
            throw new AutomationException("JSONPath extraction failed", e);
        }
    }

    /**
     * Get response as string
     */
    public String getResponseAsString(Response response) {
        try {
            return response.getBody().asString();
        } catch (Exception e) {
            logger.error("Failed to get response as string", e);
            throw new AutomationException("Failed to get response as string", e);
        }
    }

    /**
     * Log response details
     */
    private void logResponse(String method, String endpoint, Response response) {
        try {
            logger.info("{} {} - Status: {}, Time: {}ms",
                    method, endpoint, response.getStatusCode(), response.getTime());
            logger.debug("Response Headers: {}", response.getHeaders());
            logger.debug("Response Body: {}", response.getBody().asString());
        } catch (Exception e) {
            logger.warn("Failed to log response details", e);
        }
    }

    /**
     * Reset request specification for next request
     */
    private void resetRequestSpec() {
        this.requestSpec = RestAssured.given();
    }

    /**
     * Enable request/response logging
     */
    public APIManager enableLogging() {
        requestSpec = requestSpec.log().all();
        return this;
    }
}