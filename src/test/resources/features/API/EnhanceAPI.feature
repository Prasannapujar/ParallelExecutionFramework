@API
Feature: Enhanced API Tests for DemoQA BookStore
  As an API consumer
  I want to test comprehensive BookStore and Account API endpoints
  So that I can ensure all CRUD operations work correctly across different resources

  Background:
    Given I set the API base URL to "https://demoqa.com"

  # ==================== ACCOUNT RESOURCE TESTS ====================

  @Smoke @PostAPI @AccountResource @Test1
  Scenario: Create a new user account successfully
    When I create a new user account with username "newTestUser2025" and password "Test@Password123"
    Then the user account should be created successfully
    And the account API response status should be 201


  @Regression @PostAPI @AccountResource
  Scenario: Generate authentication token for valid user
    When I generate authentication token for user "testUser" with password "Test@123"
    Then authentication token should be generated successfully
    And the account API response status should be 200

  @Regression @PostAPI @AccountResource
  Scenario: Verify user authorization with valid credentials
    When I check authorization for user "testUser" with password "Test@123"
    Then the user should be authorized
    And the account API response status should be 200

  @Regression @PostAPI @AccountResource @NegativeTest
  Scenario: Attempt to create duplicate user account
    When I attempt to create user with existing username "testUser"
    Then I should receive duplicate user error
    And the account API response status should be 406

  @Regression @PostAPI @AccountResource @NegativeTest
  Scenario: Generate token with invalid credentials
    When I generate authentication token for user "invalidUser" with password "wrongPassword"
    Then I should receive invalid credentials error
    And the account API response status should be 200

  # ==================== BOOKSTORE RESOURCE TESTS ====================

  @Smoke @GetAPI @BookStoreResource
  Scenario: Retrieve all books from bookstore catalog
    When I retrieve all books from the bookstore
    Then I should receive a list of available books
    And the bookstore API response status should be 200
    And the bookstore should contain at least 8 books
    And the bookstore response time should be acceptable

  @Regression @GetAPI @BookStoreResource
  Scenario: Get specific book details by ISBN
    When I get book details for ISBN "9781449325862"
    Then I should receive complete book details
    And the bookstore API response status should be 200
    And the book with ISBN "9781449325862" should exist in catalog

  @Regression @GetAPI @BookStoreResource @NegativeTest
  Scenario: Attempt to get book with invalid ISBN
    When I attempt to get book with invalid ISBN "invalid12345"
    Then I should receive book not found error
    And the bookstore API response status should be 400

  @Regression @PostAPI @BookStoreResource
  Scenario: Add single book to user collection
    When I add books with ISBNs "9781449325862" to user "testUserId123" collection
    Then the books should be added to collection successfully
    And the bookstore API response status should be 201

  @Regression @PostAPI @BookStoreResource
  Scenario: Add multiple books to user collection
    When I add books with ISBNs "9781449325862,9781449331818" to user "testUserId123" collection
    Then the books should be added to collection successfully
    And the bookstore API response status should be 201

  @Regression @PutAPI @BookStoreResource
  Scenario: Replace book in user collection
    When I replace book "9781449325862" with "9781449331818" for user "testUserId123"
    Then the book should be replaced successfully
    And the bookstore API response status should be 200

  @Regression @DeleteAPI @BookStoreResource
  Scenario: Delete specific book from user collection
    When I delete book "9781449325862" from user "testUserId123" collection
    Then the book should be deleted from collection
    And the bookstore API response status should be 204

  @Regression @DeleteAPI @BookStoreResource
  Scenario: Delete all books from user collection
    When I delete all books from user "testUserId123" collection
    Then all books should be deleted from collection
    And the bookstore API response status should be 204

  # ==================== INTEGRATION & WORKFLOW TESTS ====================

  @Regression @IntegrationTest @WorkflowTest
  Scenario: Complete user workflow - Create account, add books, and delete
    When I create a new user account with username "workflowUser2025" and password "Workflow@Test123"
    Then the user account should be created successfully
    When I generate authentication token for user "workflowUser2025" with password "Workflow@Test123"
    Then authentication token should be generated successfully
    When I add books with ISBNs "9781449325862" to user "workflowUserId" collection
    Then the books should be added to collection successfully
    When I delete all books from user "workflowUserId" collection
    Then all books should be deleted from collection

  @Regression @IntegrationTest @BookStoreResource
  Scenario: Verify bookstore catalog contains expected books
    When I retrieve all books from the bookstore
    Then I should receive a list of available books
    When I get book details for ISBN "9781449325862"
    Then I should receive complete book details
    When I get book details for ISBN "9781449331818"
    Then I should receive complete book details

  # ==================== PERFORMANCE & VALIDATION TESTS ====================

  @Smoke @PerformanceTest
  Scenario: Verify API response times are within acceptable limits
    When I retrieve all books from the bookstore
    Then the bookstore API response status should be 200
    And the bookstore response time should be acceptable
    When I get book details for ISBN "9781449325862"
    Then the bookstore API response status should be 200
    And the bookstore response time should be acceptable

  @Regression @DataValidation @BookStoreResource
  Scenario: Validate book data structure and required fields
    When I get book details for ISBN "9781449325862"
    Then I should receive complete book details
    And the bookstore API response status should be 200

  @Regression @NegativeTest @BookStoreResource
  Scenario: Attempt unauthorized book collection operations
    When I add books with ISBNs "9781449325862" to user "unauthorizedUser" collection
    Then the bookstore API response status should be 401

  @Regression @NegativeTest @AccountResource
  Scenario: Attempt to create user with weak password
    When I create a new user account with username "weakPassUser" and password "weak"
    Then the account API response status should be 400

  @Regression @GetAPI @BookStoreResource
  Scenario Outline: Verify multiple books exist in catalog
    When I get book details for ISBN "<isbn>"
    Then I should receive complete book details
    And the bookstore API response status should be 200
    And the book with ISBN "<isbn>" should exist in catalog

    Examples:
      | isbn          |
      | 9781449325862 |
      | 9781449331818 |
      | 9781449337711 |
      | 9781449365035 |