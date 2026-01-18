package com.automation.stepdefinitions.api;



import io.cucumber.java.en.*;
import io.restassured.response.Response;
import org.automation.api.ApiClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Step definitions dedicated to API testing using constructor-based initialization
 * This class demonstrates how the direct API client approach eliminates the complexity
 * of context management while creating focused, maintainable API test operations.
 * By establishing direct ownership of API functionality, we achieve cleaner separation
 * between UI and API testing concerns, making the test suite more organized and predictable.
 */
public class APIStepDefinitions {
    private static final Logger logger = LoggerFactory.getLogger(APIStepDefinitions.class);
    private final ApiClient apiClient;

    // Local state management for API testing
    // This approach maintains API-specific test data within the class responsible
    // for API operations, creating better encapsulation than shared context objects
    private Response lastResponse;
    private String lastEndpoint;
    private String lastHttpMethod;
    private String lastRequestBody;

    /**
     * Constructor establishes direct ownership of API client functionality
     * This design choice creates a clear boundary: this class is the definitive
     * handler for all API-related test operations. The direct initialization
     * eliminates the service locator pattern complexity while providing
     * immediate access to all API client capabilities.
     */
    public APIStepDefinitions() {
        this.apiClient = new ApiClient();
        logger.debug("APIStepDefinitions initialized with direct ApiClient instance");
    }

    /**
     * API base URL configuration step
     * This step allows tests to dynamically configure the target API environment,
     * which is essential for testing against different environments (dev, staging, prod).
     * The constructor approach makes this configuration operation completely transparent
     * about which API client is being configured.
     */
    @Given("I set the API base URL to {string}")
    public void i_set_the_api_base_url_to(String baseUrl) {
        // Note: This would require adding a method to ApiClient to change base URL
        // For demonstration, we're logging the intended configuration
        logger.info("API base URL configured to: {}", baseUrl);

        // In a complete implementation, you might do:
      //  this.apiClient = new ApiClient(baseUrl);
        // this.apiClient.setBaseUrl(baseUrl);
    }

    /**
     * Request header configuration step
     * This step handles the critical task of setting HTTP headers, which are essential
     * for API authentication, content type specification, and custom application headers.
     * The direct API client access makes header management very straightforward
     * since we don't need to navigate through context objects to reach the client.
     */
    @Given("I set the request header {string} to {string}")
    public void i_set_the_request_header_to(String headerName, String headerValue) {
        apiClient.setHeader(headerName, headerValue);

        logger.debug("Set request header: {} = {}", headerName, headerValue);
    }

    /**
     * Request body configuration step
     * This step handles setting the request payload, which is fundamental for
     * POST, PUT, and PATCH operations. The constructor initialization approach
     * makes request body management clean and direct, eliminating any ambiguity
     * about which API client is receiving the body content.
     */
    @Given("I set the request body to:")
    public void i_set_the_request_body_to(String body) {
        this.lastRequestBody = body;
        apiClient.setBody(body);

        logger.debug("Request body configured with {} characters", body.length());
    }

    /**
     * Basic authentication configuration step
     * This step configures HTTP Basic Authentication, which is commonly used
     * for API security. The direct client access makes authentication setup
     * very transparent and eliminates the complexity that might arise from
     * managing authentication credentials through shared context objects.
     */
    @Given("I set basic authentication with username {string} and password {string}")
    public void i_set_basic_authentication_with_username_and_password(String username, String password) {
        apiClient.setBasicAuth(username, password);

        logger.info("Basic authentication configured for user: {}", username);
        // Note: We intentionally don't log passwords for security reasons
    }

    /**
     * Bearer token authentication configuration step
     * This step handles modern token-based authentication, which is prevalent
     * in contemporary API design. The constructor approach makes token management
     * very clean since we have direct access to the API client's authentication methods.
     */
    @Given("I set bearer token {string}")
    public void i_set_bearer_token(String token) {
        apiClient.setBearerToken(token);

        // Log only a partial token for security and debugging purposes
        String partialToken = token.length() > 10 ?
                token.substring(0, 10) + "..." : token;
        logger.debug("Bearer token authentication configured: {}", partialToken);
    }

    /**
     * Query parameter configuration step
     * This step handles URL query parameters, which are essential for filtering,
     * sorting, and pagination in REST APIs. The direct API client access makes
     * parameter management straightforward and eliminates the overhead of context navigation.
     */
    @Given("I set query parameter {string} to {string}")
    public void i_set_query_parameter_to(String paramName, String paramValue) {
        apiClient.setQueryParam(paramName, paramValue);

        logger.debug("Query parameter set: {} = {}", paramName, paramValue);
    }

    /**
     * GET request execution step
     * This step represents one of the most fundamental API operations: retrieving data.
     * The constructor initialization makes GET operations very clean because we have
     * immediate access to the client and can capture the response directly into our
     * local state management without complex context manipulation.
     */
    @When("I send a GET request to {string}")
    public void i_send_a_get_request_to(String endpoint) {
        this.lastEndpoint = endpoint;
        this.lastHttpMethod = "GET";

        // Execute the GET request and capture the response immediately
        this.lastResponse = apiClient.get(endpoint);

        logger.info("Executed GET request to: {} (Status: {}, Time: {}ms)",
                endpoint, lastResponse.getStatusCode(), lastResponse.getTime());
    }

    /**
     * POST request execution step
     * This step handles data creation operations, which are fundamental to REST APIs.
     * POST requests typically include request bodies and require careful validation
     * of both the request processing and the created resource. The direct API client
     * approach makes this operation very transparent and easy to follow.
     */
    @When("I send a POST request to {string}")
    public void i_send_a_post_request_to(String endpoint) {
        this.lastEndpoint = endpoint;
        this.lastHttpMethod = "POST";

        // Execute the POST request with any previously configured body and headers
        this.lastResponse = apiClient.post(endpoint);

        logger.info("Executed POST request to: {} (Status: {}, Time: {}ms)",
                endpoint, lastResponse.getStatusCode(), lastResponse.getTime());
    }

    /**
     * PUT request execution step
     * This step handles full resource updates, which are important for testing
     * data modification operations. PUT requests typically replace entire resources,
     * making response validation critical. The constructor approach provides
     * immediate access to response validation without context management overhead.
     */
    @When("I send a PUT request to {string}")
    public void i_send_a_put_request_to(String endpoint) {
        this.lastEndpoint = endpoint;
        this.lastHttpMethod = "PUT";

        this.lastResponse = apiClient.put(endpoint);

        logger.info("Executed PUT request to: {} (Status: {}, Time: {}ms)",
                endpoint, lastResponse.getStatusCode(), lastResponse.getTime());
    }

    /**
     * DELETE request execution step
     * This step handles resource deletion operations, which are critical for testing
     * data lifecycle management. DELETE operations require careful validation to ensure
     * resources are properly removed and appropriate status codes are returned.
     * The direct client access makes deletion testing very straightforward.
     */
    @When("I send a DELETE request to {string}")
    public void i_send_a_delete_request_to(String endpoint) {
        this.lastEndpoint = endpoint;
        this.lastHttpMethod = "DELETE";

        this.lastResponse = apiClient.delete(endpoint);

        logger.info("Executed DELETE request to: {} (Status: {}, Time: {}ms)",
                endpoint, lastResponse.getStatusCode(), lastResponse.getTime());
    }

    /**
     * Specific status code verification step
     * This step validates the exact HTTP status code returned by the API, which is
     * fundamental to REST API testing. Status codes communicate the outcome of operations
     * and are essential for proper API contract validation. The constructor approach
     * provides immediate access to response validation without context navigation.
     */
    @Then("the response status code should be {int}")
    public void the_response_status_code_should_be(int expectedStatusCode) {
        assertThat(lastResponse.getStatusCode())
                .as("Response status code should match expected value for " + lastHttpMethod + " " + lastEndpoint)
                .isEqualTo(expectedStatusCode);

        logger.info("Status code verification successful: {} for {} {}",
                expectedStatusCode, lastHttpMethod, lastEndpoint);
    }

    /**
     * Successful response verification step
     * This step validates that the API operation completed successfully by checking
     * for 2xx status codes. It's a more flexible alternative to checking specific
     * status codes when you want to verify success without caring about the exact code.
     * The direct response access makes this validation immediate and clear.
     */
    @Then("the response should be successful")
    public void the_response_should_be_successful() {
        assertThat(apiClient.isStatusCodeSuccess(lastResponse))
                .as("Response should indicate success (2xx status code) for " + lastHttpMethod + " " + lastEndpoint)
                .isTrue();

        logger.info("Success verification passed for {} {} (Status: {})",
                lastHttpMethod, lastEndpoint, lastResponse.getStatusCode());
    }

    /**
     * Client error verification step
     * This step validates 4xx client error responses, which are essential for testing
     * API error handling and validation logic. Client errors indicate problems with
     * the request itself (authentication, validation, not found, etc.). The constructor
     * approach makes error validation testing very straightforward.
     */
    @Then("the response should be a client error")
    public void the_response_should_be_a_client_error() {
        assertThat(apiClient.isStatusCodeClientError(lastResponse))
                .as("Response should indicate client error (4xx status code) for " + lastHttpMethod + " " + lastEndpoint)
                .isTrue();

        logger.info("Client error verification passed for {} {} (Status: {})",
                lastHttpMethod, lastEndpoint, lastResponse.getStatusCode());
    }

    /**
     * Server error verification step
     * This step validates 5xx server error responses, which are important for testing
     * API robustness and error handling under various conditions. Server errors indicate
     * problems on the API server side. The direct client access makes server error
     * testing very clean and focused.
     */
    @Then("the response should be a server error")
    public void the_response_should_be_a_server_error() {
        assertThat(apiClient.isStatusCodeServerError(lastResponse))
                .as("Response should indicate server error (5xx status code) for " + lastHttpMethod + " " + lastEndpoint)
                .isTrue();

        logger.info("Server error verification passed for {} {} (Status: {})",
                lastHttpMethod, lastEndpoint, lastResponse.getStatusCode());
    }

    /**
     * Response time performance verification step
     * This step validates API performance by checking response times against acceptable
     * thresholds. Performance testing is critical for ensuring APIs meet SLA requirements.
     * The constructor approach provides immediate access to timing metrics without
     * requiring context management for performance data.
     */
    @Then("the response time should be less than {long} milliseconds")
    public void the_response_time_should_be_less_than_milliseconds(long maxTime) {
        assertThat(apiClient.isResponseTimeAcceptable(lastResponse, maxTime))
                .as("Response time should be within acceptable limits for " + lastHttpMethod + " " + lastEndpoint)
                .isTrue();

        logger.info("Performance verification passed for {} {} ({}ms < {}ms)",
                lastHttpMethod, lastEndpoint, lastResponse.getTime(), maxTime);
    }

    /**
     * Response content verification step
     * This step validates that the response body contains expected text content.
     * It's essential for testing that APIs return the correct data and messaging.
     * The direct response access makes content validation very straightforward
     * without requiring context navigation to access response data.
     */
    @Then("the response should contain {string}")
    public void the_response_should_contain(String expectedText) {
        String responseBody = lastResponse.asString();

        assertThat(responseBody)
                .as("Response body should contain expected text for " + lastHttpMethod + " " + lastEndpoint)
                .contains(expectedText);

        logger.info("Content verification passed - response contains: '{}'", expectedText);
    }

    /**
     * Content type verification step
     * This step validates the response Content-Type header, which is crucial for
     * ensuring APIs return data in the expected format. Content type validation
     * is particularly important when testing API contract compliance. The constructor
     * approach makes header validation very clean and direct.
     */
    @Then("the response should have content type {string}")
    public void the_response_should_have_content_type(String expectedContentType) {
        String actualContentType = lastResponse.getContentType();

        assertThat(actualContentType)
                .as("Response content type should match expected value")
                .contains(expectedContentType);

        logger.info("Content type verification passed: {} contains {}",
                actualContentType, expectedContentType);
    }

    /**
     * Response header verification step
     * This step validates specific response headers and their values, which is
     * essential for testing API contract compliance and security headers.
     * The direct response access makes header validation immediate and transparent.
     */
    @Then("the response should have header {string} with value {string}")
    public void the_response_should_have_header_with_value(String headerName, String expectedValue) {
        String actualValue = lastResponse.getHeader(headerName);

        assertThat(actualValue)
                .as("Response header should have expected value")
                .isEqualTo(expectedValue);

        logger.info("Header verification passed: {} = {}", headerName, expectedValue);
    }

    /**
     * JSON path string value verification step
     * This step validates specific string values within JSON responses using JSONPath.
     * It's fundamental for testing API data contracts and ensuring correct data
     * is returned in structured responses. The constructor approach provides
     * immediate access to JSON parsing without context management complexity.
     */
    @Then("the response JSON should have {string} with value {string}")
    public void the_response_json_should_have_with_value(String jsonPath, String expectedValue) {
        String actualValue = lastResponse.jsonPath().getString(jsonPath);

        assertThat(actualValue)
                .as("JSON path '" + jsonPath + "' should have expected string value")
                .isEqualTo(expectedValue);

        logger.info("JSON string validation passed: {} = {}", jsonPath, expectedValue);
    }

    /**
     * JSON path integer value verification step
     * This step validates integer values within JSON responses, which is crucial
     * for testing numerical data, counts, IDs, and other quantitative API responses.
     * The direct response access makes numerical validation very clean and focused.
     */
    @Then("the response JSON should have {string} with integer value {int}")
    public void the_response_json_should_have_with_integer_value(String jsonPath, int expectedValue) {
        Integer actualValue = lastResponse.jsonPath().getInt(jsonPath);

        assertThat(actualValue)
                .as("JSON path '" + jsonPath + "' should have expected integer value")
                .isEqualTo(expectedValue);

        logger.info("JSON integer validation passed: {} = {}", jsonPath, expectedValue);
    }

    /**
     * JSON path boolean value verification step
     * This step validates boolean values within JSON responses, which is important
     * for testing flags, status indicators, and other binary state information
     * returned by APIs. The constructor approach makes boolean validation straightforward.
     */
    @Then("the response JSON should have {string} as boolean {string}")
    public void the_response_json_should_have_as_boolean(String jsonPath, String expectedBooleanValue) {
        Boolean actualValue = lastResponse.jsonPath().getBoolean(jsonPath);
        Boolean expectedValue = Boolean.parseBoolean(expectedBooleanValue);

        assertThat(actualValue)
                .as("JSON path '" + jsonPath + "' should have expected boolean value")
                .isEqualTo(expectedValue);

        logger.info("JSON boolean validation passed: {} = {}", jsonPath, expectedValue);
    }

    /**
     * JSON array size verification step
     * This step validates the size of JSON arrays in responses, which is essential
     * for testing collection endpoints, pagination, and list-based API operations.
     * The direct response access makes array size validation very clean without
     * requiring complex context management for collection data.
     */
    @Then("the response JSON array {string} should have size {int}")
    public void the_response_json_array_should_have_size(String jsonPath, int expectedSize) {
        int actualSize = lastResponse.jsonPath().getList(jsonPath).size();

        assertThat(actualSize)
                .as("JSON array at path '" + jsonPath + "' should have expected size")
                .isEqualTo(expectedSize);

        logger.info("JSON array size validation passed: {} has {} elements", jsonPath, actualSize);
    }

    /**
     * Response emptiness verification step
     * This step ensures the API response contains meaningful content rather than
     * empty responses. It's important for validating that APIs provide proper
     * responses rather than just successful status codes with no content.
     * The constructor approach makes content presence validation immediate.
     */
    @Then("the response should not be empty")
    public void the_response_should_not_be_empty() {
        String responseBody = lastResponse.asString();

        assertThat(responseBody)
                .as("Response body should contain meaningful content")
                .isNotEmpty();

        logger.info("Response content validation passed - body is not empty ({} characters)",
                responseBody.length());
    }

    /**
     * Response data extraction and storage step
     * This step extracts specific values from API responses for use in subsequent
     * test steps. It's essential for testing workflows where one API call's response
     * provides data needed for subsequent operations (like extracting an ID for deletion).
     * The constructor approach makes data extraction and local storage very clean.
     */
    @Then("I save the response value {string} as {string}")
    public void i_save_the_response_value_as(String jsonPath, String contextKey) {
        String value = lastResponse.jsonPath().getString(jsonPath);

        // In the constructor approach, we store extracted values locally
        // rather than in a shared context. For demonstration, we'll just log this.
        // In practice, you might store in instance variables or a local Map

        logger.info("Extracted and would save response value '{}' from path '{}' as key '{}'",
                value, jsonPath, contextKey);
    }

    /**
     * Comprehensive API response validation step
     * This step performs multi-faceted validation of API responses, combining
     * status code, content type, timing, and content checks. It demonstrates
     * how the constructor approach makes complex validation scenarios very
     * manageable since we have direct access to all response validation methods.
     */
    @Then("the API response should be valid and complete")
    public void the_api_response_should_be_valid_and_complete() {
        // Multi-level validation combining several checks
        // This type of comprehensive validation is much cleaner with direct response access

        // Verify successful operation
        assertThat(apiClient.isStatusCodeSuccess(lastResponse))
                .as("Response should indicate success")
                .isTrue();

        // Verify reasonable response time (under 5 seconds)
        assertThat(apiClient.isResponseTimeAcceptable(lastResponse, 5000))
                .as("Response time should be acceptable")
                .isTrue();

        // Verify response has content
        assertThat(lastResponse.asString())
                .as("Response should not be empty")
                .isNotEmpty();

        logger.info("Comprehensive API response validation successful for {} {} (Status: {}, Time: {}ms)",
                lastHttpMethod, lastEndpoint, lastResponse.getStatusCode(), lastResponse.getTime());
    }
}