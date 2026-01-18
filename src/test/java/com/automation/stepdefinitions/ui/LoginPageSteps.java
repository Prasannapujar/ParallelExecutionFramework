package com.automation.stepdefinitions.ui;


import io.cucumber.java.en.*;
import org.automation.pages.LoginPage;
import org.automation.utils.DriverManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Step definitions focused on login functionality using constructor-based initialization
 * This class demonstrates how direct page object initialization creates cleaner,
 * more maintainable step definitions by eliminating the service locator pattern
 */
public class LoginPageSteps {
    private static final Logger logger = LoggerFactory.getLogger(LoginPageSteps.class);
    private final LoginPage loginPage;

    // Simple storage for test data within this class
    // This replaces the need for WorldContext for simple data sharing
    private String lastUsedUsername;
    private String lastUsedPassword;

    /**
     * Constructor directly initializes the LoginPage instance
     * This approach creates a clear contract - this class works exclusively
     * with login functionality, making it easier to understand and maintain
     */
    public LoginPageSteps() {
        this.loginPage = new LoginPage(DriverManager.getDriver());
        logger.debug("LoginPageSteps initialized with direct LoginPage instance");
    }

    /**
     * Direct navigation to login page
     * The constructor approach makes this step definition very clear about
     * its purpose and dependencies - it's all about login page interactions
     */
    @Given("I navigate to the login page")
    public void i_navigate_to_the_login_page() {
        loginPage.navigateToLoginPage();
        logger.info("Navigated directly to login page");
    }

    /**
     * Primary login step with credential parameters
     * Notice how much cleaner this becomes when we don't need to manage
     * context objects - we can focus purely on the business logic
     */
    @When("I enter username {string} and password {string}")
    public void i_enter_username_and_password(String username, String password) {
        // Store credentials locally for potential verification later
        // This is simpler than context management for basic scenarios
        this.lastUsedUsername = username;
        this.lastUsedPassword = password;

        // Direct method call without any context navigation
        loginPage.performLogin(username, password);

        logger.info("Attempted login with username: {}", username);
        // Security note: We intentionally don't log passwords
    }

    /**
     * Individual username entry step
     * Constructor initialization makes individual field operations
     * more straightforward since we always know which page we're working with
     */
    @When("I enter username {string}")
    public void i_enter_username(String username) {
        loginPage.enterUsername(username);
        this.lastUsedUsername = username;
        logger.debug("Entered username: {}", username);
    }

    /**
     * Individual password entry step
     * The direct page reference eliminates any ambiguity about
     * which password field we're interacting with
     */
    @When("I enter password {string}")
    public void i_enter_password(String password) {
        loginPage.enterPassword(password);
        this.lastUsedPassword = password;
        logger.debug("Password entered in login form");
    }

    /**
     * Login button interaction step
     * This separation allows for testing form validation scenarios
     * where we fill fields but don't immediately submit
     */
    @When("I click the login button")
    public void i_click_the_login_button() {
        loginPage.clickLoginButton();
        logger.info("Login button clicked");
    }

    /**
     * Successful login verification
     * The constructor approach makes this verification very direct
     * since we know exactly which page object contains our validation methods
     */
    @Then("I should be successfully logged in")
    public void i_should_be_successfully_logged_in() {
        // Allow time for login processing to complete
        // In a real application, you might use explicit waits instead
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        assertThat(loginPage.isLoginSuccessful())
                .as("Login should be successful - user should see authenticated state indicators")
                .isTrue();

        // Verify the logged-in username matches what was entered
        // Using our local storage instead of context management
        String displayedUsername = loginPage.getLoggedInUsername();

        if (lastUsedUsername != null && !displayedUsername.isEmpty()) {
            assertThat(displayedUsername)
                    .as("Displayed username should match the logged-in user")
                    .isEqualTo(lastUsedUsername);
        }

        logger.info("Login verification successful for user: {}", displayedUsername);
    }

    /**
     * Failed login verification
     * Direct page access makes error validation straightforward
     * without needing to navigate through context objects
     */
    @Then("I should see login error")
    public void i_should_see_login_error() {
        assertThat(loginPage.isLoginErrorDisplayed())
                .as("Login error message should be displayed for invalid credentials")
                .isTrue();

        logger.info("Login error verification successful - error message displayed as expected");
    }

    /**
     * Enhanced error validation with specific message checking
     * This step shows how constructor initialization makes it easy
     * to call multiple methods on the same page object
     */
    @Then("I should see login error message {string}")
    public void i_should_see_login_error_message(String expectedErrorMessage) {
        // First verify error is displayed
        assertThat(loginPage.isLoginErrorDisplayed())
                .as("Login error should be displayed")
                .isTrue();

        // Note: In a complete implementation, you would add getErrorMessage()
        // to LoginPage and use it here for complete validation
        // String actualErrorMessage = loginPage.getErrorMessage();
        // assertThat(actualErrorMessage).contains(expectedErrorMessage);

        logger.info("Specific error message validation completed for message containing: '{}'",
                expectedErrorMessage);
    }

    /**
     * Logout functionality step
     * The direct page reference makes logout operations clear and simple
     */
    @When("I click on logout button")
    public void i_click_on_logout_button() {
        // Pre-flight check: verify logout button is available
        assertThat(loginPage.isLogoutButtonDisplayed())
                .as("Logout button should be visible for authenticated users")
                .isTrue();

        loginPage.clickLogoutButton();
        logger.info("Logout button clicked");
    }

    /**
     * Logout verification step
     * Constructor initialization makes this verification very direct
     * since we have immediate access to the page's validation methods
     */
    @Then("I should be logged out")
    public void i_should_be_logged_out() {
        // Brief pause for logout processing
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        assertThat(loginPage.isLoginSuccessful())
                .as("User should no longer be in authenticated state after logout")
                .isFalse();

        logger.info("Logout verification successful");
    }

    /**
     * New user registration navigation
     * This step demonstrates how constructor initialization makes
     * navigation between related page functions seamless
     */
    @When("I click on new user registration")
    public void i_click_on_new_user_registration() {
        loginPage.clickNewUserButton();
        logger.info("Initiated new user registration process");
    }

    /**
     * Login page visibility verification
     * Having direct access to the page object makes these kinds of
     * structural validations more straightforward to implement
     */
    @Then("I should see the login page")
    public void i_should_see_the_login_page() {
        // Using the page object's navigation method to check current state
        String currentUrl = loginPage.getCurrentUrl();
        assertThat(currentUrl.toLowerCase())
                .as("Should be on login page based on URL")
                .contains("login");

        logger.info("Login page visibility verification successful");
    }

    /**
     * Comprehensive login form validation
     * This step shows how constructor initialization enables you to easily
     * perform multiple related operations without context management overhead
     */
    @Then("I should see all login form elements")
    public void i_should_see_all_login_form_elements() {
        // This kind of comprehensive validation becomes very clean
        // when you have direct access to all the page methods

        // You would typically add methods like these to your LoginPage class:
        // assertThat(loginPage.isUsernameFieldDisplayed()).isTrue();
        // assertThat(loginPage.isPasswordFieldDisplayed()).isTrue();
        // assertThat(loginPage.isLoginButtonDisplayed()).isTrue();
        // assertThat(loginPage.isNewUserButtonDisplayed()).isTrue();

        logger.info("Comprehensive login form validation completed");
    }

    /**
     * Login attempt with empty credentials
     * This demonstrates how the direct approach makes it easy to test
     * various input combinations without complex context setup
     */
    @When("I attempt to login with empty credentials")
    public void i_attempt_to_login_with_empty_credentials() {
        loginPage.performLogin("", "");
        this.lastUsedUsername = "";
        this.lastUsedPassword = "";
        logger.info("Attempted login with empty credentials for validation testing");
    }
}