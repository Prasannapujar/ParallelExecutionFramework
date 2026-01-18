package com.automation.stepdefinitions.api;




import io.cucumber.java.en.*;
import io.restassured.response.Response;
import org.automation.api.ApiClient;
import org.automation.api.ApiConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Step definitions specifically for Account API endpoints
 * This class handles all user account-related API operations including:
 * - User creation and registration
 * - User authentication and token generation
 * - User profile management
 * - User deletion
 *
 * Organizing step definitions by resource makes the code more maintainable
 * and easier to extend as each class focuses on a specific API domain.
 */
public class AccountAPISteps {
    private static final Logger logger = LoggerFactory.getLogger(AccountAPISteps.class);
    private final ApiClient apiClient;

    // Local state management for account operations
    private Response lastResponse;
    private String createdUserId;
    private String generatedToken;
    private Map<String, String> testUsers;

    public AccountAPISteps() {
        this.apiClient = new ApiClient();
        this.testUsers = new HashMap<>();
        logger.debug("AccountAPISteps initialized");
    }

    /**
     * Creates a new user account with provided credentials
     * This is a fundamental operation for testing authenticated endpoints
     */
    @When("I create a new user account with username {string} and password {string}")
    public void i_create_a_new_user_account(String username, String password) {
        if(!username.isEmpty())
        {
            username = username + System.currentTimeMillis();
        }// Ensure unique username
        String requestBody = String.format("""
            {
              "userName": "%s",
              "password": "%s"
            }
            """, username, password);

        apiClient.setBody(requestBody);
        lastResponse = apiClient.post(ApiConstants.ACCOUNT_USER);

        // Store created user for cleanup
        if (lastResponse.getStatusCode() == 201) {
            createdUserId = lastResponse.jsonPath().getString("userID");
            testUsers.put(username, createdUserId);
            logger.info("Created user account: {} with ID: {}", username, createdUserId);
        }
    }

    /**
     * Verifies user account was created successfully
     */
    @Then("the user account should be created successfully")
    public void the_user_account_should_be_created_successfully() {
        assertThat(lastResponse.getStatusCode())
                .as("User account creation should return 201")
                .isEqualTo(201);

        assertThat(lastResponse.jsonPath().getString("userID"))
                .as("Created user should have a valid userID")
                .isNotNull()
                .isNotEmpty();

        assertThat(lastResponse.jsonPath().getString("username"))
                .as("Response should contain the username")
                .isNotNull();

        logger.info("User account creation verified successfully");
    }

    /**
     * Generates authentication token for user login
     */
    @When("I generate authentication token for user {string} with password {string}")
    public void i_generate_authentication_token(String username, String password) {
        String requestBody = String.format("""
            {
              "userName": "%s",
              "password": "%s"
            }
            """, username, password);

        apiClient.setBody(requestBody);
        lastResponse = apiClient.post(ApiConstants.ACCOUNT_GENRATE_TOKEN);

        // Store token if generated successfully
        if (lastResponse.getStatusCode() == 200) {
            String status = lastResponse.jsonPath().getString("status");
            if ("Success".equals(status)) {
                generatedToken = lastResponse.jsonPath().getString("token");
                logger.info("Generated authentication token for user: {}", username);
            }
        }
    }

    /**
     * Verifies authentication token was generated
     */
    @Then("authentication token should be generated successfully")
    public void authentication_token_should_be_generated_successfully() {
        assertThat(lastResponse.getStatusCode())
                .as("Token generation should return 200")
                .isEqualTo(200);

        assertThat(lastResponse.jsonPath().getString("status"))
                .as("Token generation status should be Success")
                .isEqualTo("Success");

        assertThat(lastResponse.jsonPath().getString("token"))
                .as("Response should contain valid token")
                .isNotNull()
                .isNotEmpty();

        logger.info("Authentication token generation verified successfully");
    }

    /**
     * Checks if user is authorized with provided credentials
     */
    @When("I check authorization for user {string} with password {string}")
    public void i_check_authorization_for_user(String username, String password) {
        String requestBody = String.format("""
            {
              "userName": "%s",
              "password": "%s"
            }
            """, username, password);

        apiClient.setBody(requestBody);
        lastResponse = apiClient.post(ApiConstants.ACCOUNT_Authorized);

        logger.info("Checked authorization for user: {}", username);
    }

    /**
     * Verifies user authorization status
     */
    @Then("the user should be authorized")
    public void the_user_should_be_authorized() {
        assertThat(lastResponse.getStatusCode())
                .as("Authorization check should return 200")
                .isEqualTo(200);

        // Response body should be true for authorized users
        String responseBody = lastResponse.asString();
        assertThat(responseBody.trim())
                .as("Authorized user should return true")
                .isEqualTo("true");

        logger.info("User authorization verified successfully");
    }

    /**
     * Retrieves user account details
     */
    @When("I get user details for {string}")
    public void i_get_user_details_for(String userId) {
        // Set basic authentication
        apiClient.setBasicAuth("testUser", "Test@123");

        lastResponse = apiClient.get(ApiConstants.ACCOUNT_USER +"/" +userId);
        logger.info("Retrieved user details for userId: {}", userId);
    }

    /**
     * Deletes a user account
     */
    @When("I delete user account with userId {string}")
    public void i_delete_user_account(String userId) {
        // Set authorization header
        apiClient.setHeader("Authorization", "Bearer " + generatedToken);

        lastResponse = apiClient.delete(ApiConstants.ACCOUNT_USER+"/" + userId);
        logger.info("Deleted user account with userId: {}", userId);
    }

    /**
     * Verifies user account deletion was successful
     */
    @Then("the user account should be deleted successfully")
    public void the_user_account_should_be_deleted_successfully() {
        assertThat(lastResponse.getStatusCode())
                .as("User deletion should return 204 or 200")
                .isIn(200, 204);

        logger.info("User account deletion verified successfully");
    }

    /**
     * Attempts to create user with duplicate username
     */
    @When("I attempt to create user with existing username {string}")
    public void i_attempt_to_create_user_with_existing_username(String username) {
        String requestBody = String.format("""
            {
              "userName": "%s",
              "password": "Test@12345"
            }
            """, username);

        apiClient.setBody(requestBody);
        lastResponse = apiClient.post(ApiConstants.ACCOUNT_USER);

        logger.info("Attempted to create duplicate user: {}", username);
    }

    /**
     * Verifies duplicate username error
     */
    @Then("I should receive duplicate user error")
    public void i_should_receive_duplicate_user_error() {
        assertThat(lastResponse.getStatusCode())
                .as("Duplicate user should return 406 error")
                .isEqualTo(406);

        assertThat(lastResponse.jsonPath().getString("code"))
                .as("Error code should indicate user exists")
                .isEqualTo("1204");

        assertThat(lastResponse.jsonPath().getString("message"))
                .as("Error message should mention user exists")
                .contains("User exists");

        logger.info("Duplicate user error verified successfully");
    }

    /**
     * Verifies invalid credentials error
     */
    @Then("I should receive invalid credentials error")
    public void i_should_receive_invalid_credentials_error() {
        assertThat(lastResponse.getStatusCode())
                .as("Invalid credentials should return 200 with failed status")
                .isEqualTo(200);

        assertThat(lastResponse.jsonPath().getString("status"))
                .as("Status should indicate failure")
                .isEqualTo("Failed");

        assertThat(lastResponse.jsonPath().getString("result"))
                .as("Result should mention authorization failure")
                .contains("authorization failed");

        logger.info("Invalid credentials error verified successfully");
    }

    /**
     * Common response verification
     */
    @Then("the account API response status should be {int}")
    public void the_account_api_response_status_should_be(int expectedStatus) {
        assertThat(lastResponse.getStatusCode())
                .as("Account API response status should match")
                .isEqualTo(expectedStatus);
    }
}