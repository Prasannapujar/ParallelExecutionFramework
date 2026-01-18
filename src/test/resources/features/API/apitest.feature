@API
Feature: API Tests for DemoQA BookStore
  As an API consumer
  I want to test the BookStore API endpoints
  So that I can ensure the API works correctly

  Background:
    Given I set the API base URL to "https://demoqa.com"

  @Smoke @GetBooks
  Scenario: Get all books from BookStore API
    When I send a GET request to "/BookStore/v1/Books"
    Then the response status code should be 200
    And the response should be successful
    And the response time should be less than 3000 milliseconds
    And the response should have content type "application/json"
    And the response should not be empty

  @Smoke @GetBook
  Scenario: Get specific book details
    When I send a GET request to "/BookStore/v1/Book?ISBN=9781449325862"
    Then the response status code should be 200
    And the response should be successful
    And the response JSON should have "isbn" with value "9781449325862"
    And the response JSON should have "title" with value "Git Pocket Guide"

  @Regression @InvalidISBN
  Scenario: Get book with invalid ISBN
    When I send a GET request to "/BookStore/v1/Book?ISBN=invalid123"
    Then the response status code should be 400
    And the response should be a client error
    And the response JSON should have "code" with value "1205"
    And the response JSON should have "message" with value "ISBN supplied is not available in Books Collection!"

  @Regression @UserAccount @Test1
  Scenario: Create new user account
    Given I set the request body to:
    """
    {
      "userName": "testuser123",
      "password": "TestPassword@123"
    }
    """
    When I send a POST request to "/Account/v1/User"
    Then the response status code should be 201
    And the response should be successful
    And the response JSON should have "username" with value "testuser123"
    And I save the response value "userID" as "createdUserId"

  @Regression @UserLogin
  Scenario: Generate auth token for user
    Given I set the request body to:
    """
    {
      "userName": "testuser",
      "password": "TestPassword@123"
    }
    """
    When I send a POST request to "/Account/v1/GenerateToken"
    Then the response status code should be 200
    And the response should be successful
    And the response JSON should have "status" with value "Success"
    And the response JSON should have "result" with value "User authorized successfully."

  @Regression @InvalidLogin
  Scenario: Try to generate token with invalid credentials
    Given I set the request body to:
    """
    {
      "userName": "invaliduser",
      "password": "wrongpassword"
    }
    """
    When I send a POST request to "/Account/v1/GenerateToken"
    Then the response status code should be 200
    And the response JSON should have "status" with value "Failed"
    And the response JSON should have "result" with value "User authorization failed."

  @Regression @Authorized
  Scenario: Check if user is authorized
    Given I set the request body to:
    """
    {
      "userName": "testuser",
      "password": "TestPassword@123"
    }
    """
    When I send a POST request to "/Account/v1/Authorized"
    Then the response status code should be 200
    And the response should be successful
    And the response JSON should have as boolean "true"

  @Regression @UserBooks
  Scenario: Get user's book collection
    Given I set basic authentication with username "testuser" and password "TestPassword@123"
    When I send a GET request to "/Account/v1/User/testuser123"
    Then the response status code should be 200
    And the response should be successful
    And the response JSON should have "userId" with value "testuser123"

  @Regression @AddBooks
  Scenario: Add books to user collection
    Given I set basic authentication with username "testuser" and password "TestPassword@123"
    And I set the request body to:
    """
    {
      "userId": "testuser123",
      "collectionOfIsbns": [
        {
          "isbn": "9781449325862"
        }
      ]
    }
    """
    When I send a POST request to "/BookStore/v1/Books"
    Then the response status code should be 201
    And the response should be successful

  @Regression @DeleteBooks
  Scenario: Delete all books from user collection
    Given I set basic authentication with username "testuser" and password "TestPassword@123"
    When I send a DELETE request to "/BookStore/v1/Books?UserId=testuser123"
    Then the response status code should be 204