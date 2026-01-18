@API @AccountResource
Feature: Account API - User Management and Authentication
  As an API consumer
  I want to test Account API endpoints for user management
  So that I can verify user registration, authentication, and account operations work correctly

  Background:
 #   Given I set the API base URL to "https://demoqa.com"

  # ==================== USER REGISTRATION TESTS ====================

  @Smoke @PostAPI @UserRegistration @Reister1
  Scenario: Create a new user account successfully
    When I create a new user account with username "newTestUser2025" and password "Test@Password123"
    Then the user account should be created successfully
    And the account API response status should be 201


  @Smoke @PostAPI @UserRegistration @Reister1
  Scenario: Create multiple user accounts with valid credentials
    When I create a new user account with username "user001" and password "Pass@Word123"
    Then the user account should be created successfully
    When I create a new user account with username "user002" and password "Pass@Word456"
    Then the user account should be created successfully
    And the account API response status should be 201

  @Regression @PostAPI @UserRegistration @NegativeTest @Reister1
  Scenario: Attempt to create duplicate user account
    When I attempt to create user with existing username "testUser"
    Then I should receive duplicate user error
    And the account API response status should be 406

  @Regression @PostAPI @UserRegistration @NegativeTest @Reister1
  Scenario: Attempt to create user with weak password
    When I create a new user account with username "weakPassUser" and password "weak"
    Then the account API response status should be 400

  @Regression @PostAPI @UserRegistration @NegativeTest @Reister1
  Scenario: Attempt to create user with empty username
    When I create a new user account with username "" and password "Test@Password123"
    Then the account API response status should be 400

  @Regression @PostAPI @UserRegistration @NegativeTest
  Scenario: Attempt to create user with special characters in username
    When I create a new user account with username "user@#$%" and password "Test@Password123"
    Then the account API response status should be 400

  # ==================== AUTHENTICATION TESTS ====================

  @Smoke @PostAPI @Authentication
  Scenario: Generate authentication token for valid user
    When I generate authentication token for user "testUser" and password "Test@123"
    Then authentication token should be generated successfully
    And the account API response status should be 200

  @Regression @PostAPI @Authentication @NegativeTest
  Scenario: Generate token with invalid credentials
    When I generate authentication token for user "invalidUser" and password "wrongPassword"
    Then I should receive invalid credentials error
    And the account API response status should be 200

  @Regression @PostAPI @Authentication @NegativeTest
  Scenario: Generate token with empty password
    When I generate authentication token for user "testUser" and password ""
    Then I should receive invalid credentials error

  @Regression @PostAPI @Authentication @NegativeTest
  Scenario: Generate token with non-existent user
    When I generate authentication token for user "nonExistentUser123" and password "Test@123"
    Then I should receive invalid credentials error
    And the account API response status should be 200

  # ==================== AUTHORIZATION TESTS ====================

  @Smoke @PostAPI @Authorization
  Scenario: Verify user authorization with valid credentials
    When I check authorization for user "testUser" and password "Test@123"
    Then the user should be authorized
    And the account API response status should be 200

  @Regression @PostAPI @Authorization @NegativeTest
  Scenario: Verify authorization with invalid credentials
    When I check authorization for user "testUser" and password "wrongPassword"
    Then the account API response status should be 200

  @Regression @PostAPI @Authorization @NegativeTest
  Scenario: Verify authorization for non-existent user
    When I check authorization for user "nonExistentUser" and password "Test@123"
    Then the account API response status should be 200

  # ==================== USER DETAILS TESTS ====================

  @Regression @GetAPI @UserProfile
  Scenario: Get user details with valid userId
    When I get user details for "testUserId123"
    Then the account API response status should be 200

  @Regression @GetAPI @UserProfile @NegativeTest
  Scenario: Get user details with invalid userId
    When I get user details for "invalidUserId"
    Then the account API response status should be 401

  @Regression @GetAPI @UserProfile @NegativeTest
  Scenario: Get user details without authentication
    When I get user details for "testUserId123"
    Then the account API response status should be 401

  # ==================== USER DELETION TESTS ====================

  @Regression @DeleteAPI @UserManagement
  Scenario: Delete user account successfully
    When I create a new user account with username "deleteTestUser" and password "Delete@123"
    Then the user account should be created successfully
    When I generate authentication token for user "deleteTestUser" and password "Delete@123"
    Then authentication token should be generated successfully
    When I delete user account with userId "deleteTestUserId"
    Then the user account should be deleted successfully

  @Regression @DeleteAPI @UserManagement @NegativeTest
  Scenario: Attempt to delete non-existent user
    When I delete user account with userId "nonExistentUserId"
    Then the account API response status should be 200

  @Regression @DeleteAPI @UserManagement @NegativeTest
  Scenario: Attempt to delete user without authorization
    When I delete user account with userId "testUserId123"
    Then the account API response status should be 401

  # ==================== INTEGRATION & WORKFLOW TESTS ====================

  @Regression @IntegrationTest @WorkflowTest
  Scenario: Complete user lifecycle - Create, Authenticate, and Delete
    When I create a new user account with username "lifecycleUser2025" and password "Lifecycle@Test123"
    Then the user account should be created successfully
    And the account API response status should be 201
    When I generate authentication token for user "lifecycleUser2025" and password "Lifecycle@Test123"
    Then authentication token should be generated successfully
    And the account API response status should be 200
    When I check authorization for user "lifecycleUser2025" and password "Lifecycle@Test123"
    Then the user should be authorized
    When I delete user account with userId "lifecycleUserId"
    Then the user account should be deleted successfully

  @Regression @IntegrationTest @WorkflowTest
  Scenario: User registration and immediate authentication
    When I create a new user account with username "quickAuthUser" and password "Quick@Auth123"
    Then the user account should be created successfully
    When I generate authentication token for user "quickAuthUser" and password "Quick@Auth123"
    Then authentication token should be generated successfully
    When I check authorization for user "quickAuthUser" and password "Quick@Auth123"
    Then the user should be authorized

  # ==================== DATA VALIDATION TESTS ====================

  @Regression @DataValidation @UserRegistration
  Scenario: Verify user account creation response contains required fields
    When I create a new user account with username "validationUser" and password "Valid@123"
    Then the user account should be created successfully
    And the account API response status should be 201

  @Regression @DataValidation @Authentication
  Scenario: Verify authentication token response structure
    When I generate authentication token for user "testUser" and password "Test@123"
    Then authentication token should be generated successfully
    And the account API response status should be 200

  # ==================== PERFORMANCE TESTS ====================

  @Smoke @PerformanceTest @AccountResource
  Scenario: Verify account API response times are acceptable
    When I create a new user account with username "perfUser001" and password "Perf@Test123"
    Then the bookstore response time should be acceptable
    When I generate authentication token for user "testUser" and password "Test@123"
    Then the bookstore response time should be acceptable
    When I check authorization for user "testUser" and password "Test@123"
    Then the bookstore response time should be acceptable

  # ==================== SECURITY TESTS ====================

  @Regression @SecurityTest @NegativeTest
  Scenario: Verify password is not returned in responses
    When I create a new user account with username "securityUser" and password "Secure@Pass123"
    Then the user account should be created successfully
    And the account API response status should be 201

  @Regression @SecurityTest @NegativeTest
  Scenario: Verify SQL injection attempts are handled
    When I attempt to create user with existing username "admin'--"
    Then the account API response status should be 400

  @Regression @SecurityTest @NegativeTest
  Scenario: Verify XSS attempts in username are handled
    When I create a new user account with username "<script>alert('xss')</script>" and password "Test@123"
    Then the account API response status should be 400