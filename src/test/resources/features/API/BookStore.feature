@API @BookStoreResource
Feature: BookStore API - Book Catalog and Collection Management
  As an API consumer
  I want to test BookStore API endpoints for book operations
  So that I can verify book catalog retrieval and collection management work correctly

#  Background:
 #   Given I set the API base URL to "https://demoqa.com"

  # ==================== BOOK CATALOG TESTS ====================

  @Smoke @GetAPI @BookCatalog
  Scenario: Retrieve all books from bookstore catalog
    When I retrieve all books from the bookstore
    Then I should receive a list of available books
    And the bookstore API response status should be 200
    And the bookstore should contain at least 8 books
    And the bookstore response time should be acceptable

  @Regression @GetAPI @BookCatalog
  Scenario: Verify bookstore catalog returns valid book structure
    When I retrieve all books from the bookstore
    Then I should receive a list of available books
    And the bookstore API response status should be 200

  @Smoke @GetAPI @BookCatalog @PerformanceTest
  Scenario: Verify book catalog retrieval performance
    When I retrieve all books from the bookstore
    Then the bookstore API response status should be 200
    And the bookstore response time should be acceptable

  # ==================== INDIVIDUAL BOOK TESTS ====================

  @Smoke @GetAPI @BookDetails
  Scenario: Get specific book details by ISBN
    When I get book details for ISBN "9781449325862"
    Then I should receive complete book details
    And the bookstore API response status should be 200
    And the book with ISBN "9781449325862" should exist in catalog

  @Regression @GetAPI @BookDetails
  Scenario: Get book details for Git Pocket Guide
    When I get book details for ISBN "9781449325862"
    Then I should receive complete book details
    And the bookstore API response status should be 200

  @Regression @GetAPI @BookDetails
  Scenario: Get book details for Learning JavaScript Design Patterns
    When I get book details for ISBN "9781449331818"
    Then I should receive complete book details
    And the bookstore API response status should be 200

  @Regression @GetAPI @BookDetails @NegativeTest
  Scenario: Attempt to get book with invalid ISBN
    When I attempt to get book with invalid ISBN "invalid12345"
    Then I should receive book not found error
    And the bookstore API response status should be 400

  @Regression @GetAPI @BookDetails @NegativeTest
  Scenario: Attempt to get book with empty ISBN
    When I attempt to get book with invalid ISBN ""
    Then the bookstore API response status should be 400

  @Regression @GetAPI @BookDetails @NegativeTest
  Scenario: Attempt to get book with non-existent ISBN
    When I attempt to get book with invalid ISBN "9999999999999"
    Then I should receive book not found error
    And the bookstore API response status should be 400

  # ==================== ADD BOOKS TO COLLECTION TESTS ====================

  @Smoke @PostAPI @BookCollection
  Scenario: Add single book to user collection
    When I add books with ISBNs "9781449325862" to user "testUserId123" collection
    Then the books should be added to collection successfully
    And the bookstore API response status should be 201

  @Regression @PostAPI @BookCollection
  Scenario: Add multiple books to user collection
    When I add books with ISBNs "9781449325862,9781449331818" to user "testUserId123" collection
    Then the books should be added to collection successfully
    And the bookstore API response status should be 201

  @Regression @PostAPI @BookCollection
  Scenario: Add three books to user collection at once
    When I add books with ISBNs "9781449325862,9781449331818,9781449337711" to user "testUserId123" collection
    Then the books should be added to collection successfully
    And the bookstore API response status should be 201

  @Regression @PostAPI @BookCollection @NegativeTest
  Scenario: Attempt to add book with invalid ISBN to collection
    When I add books with ISBNs "invalid123" to user "testUserId123" collection
    Then the bookstore API response status should be 400

  @Regression @PostAPI @BookCollection @NegativeTest
  Scenario: Attempt to add books without authentication
    When I add books with ISBNs "9781449325862" to user "unauthorizedUser" collection
    Then the bookstore API response status should be 401

  @Regression @PostAPI @BookCollection @NegativeTest
  Scenario: Attempt to add duplicate book to collection
    When I add books with ISBNs "9781449325862" to user "testUserId123" collection
    Then the books should be added to collection successfully
    When I add books with ISBNs "9781449325862" to user "testUserId123" collection
    Then the bookstore API response status should be 400

  # ==================== UPDATE BOOK IN COLLECTION TESTS ====================

  @Regression @PutAPI @BookCollection
  Scenario: Replace book in user collection
    When I replace book "9781449325862" with "9781449331818" for user "testUserId123"
    Then the book should be replaced successfully
    And the bookstore API response status should be 200

  @Regression @PutAPI @BookCollection
  Scenario: Replace book with different book in collection
    When I replace book "9781449331818" with "9781449337711" for user "testUserId123"
    Then the book should be replaced successfully
    And the bookstore API response status should be 200

  @Regression @PutAPI @BookCollection @NegativeTest
  Scenario: Attempt to replace non-existent book in collection
    When I replace book "9999999999999" with "9781449325862" for user "testUserId123"
    Then the bookstore API response status should be 400

  @Regression @PutAPI @BookCollection @NegativeTest
  Scenario: Attempt to replace book without authentication
    When I replace book "9781449325862" with "9781449331818" for user "unauthorizedUser"
    Then the bookstore API response status should be 401

  # ==================== DELETE BOOK FROM COLLECTION TESTS ====================

  @Regression @DeleteAPI @BookCollection
  Scenario: Delete specific book from user collection
    When I delete book "9781449325862" from user "testUserId123" collection
    Then the book should be deleted from collection
    And the bookstore API response status should be 204

  @Regression @DeleteAPI @BookCollection
  Scenario: Delete another book from user collection
    When I delete book "9781449331818" from user "testUserId123" collection
    Then the book should be deleted from collection
    And the bookstore API response status should be 204

  @Smoke @DeleteAPI @BookCollection
  Scenario: Delete all books from user collection
    When I delete all books from user "testUserId123" collection
    Then all books should be deleted from collection
    And the bookstore API response status should be 204

  @Regression @DeleteAPI @BookCollection @NegativeTest
  Scenario: Attempt to delete non-existent book from collection
    When I delete book "9999999999999" from user "testUserId123" collection
    Then the bookstore API response status should be 400

  @Regression @DeleteAPI @BookCollection @NegativeTest
  Scenario: Attempt to delete book without authentication
    When I delete book "9781449325862" from user "unauthorizedUser" collection
    Then the bookstore API response status should be 401

  @Regression @DeleteAPI @BookCollection @NegativeTest
  Scenario: Attempt to delete all books without authentication
    When I delete all books from user "unauthorizedUser" collection
    Then the bookstore API response status should be 401

  # ==================== INTEGRATION & WORKFLOW TESTS ====================

  @Regression @IntegrationTest @WorkflowTest
  Scenario: Complete book collection workflow - Add, Replace, and Delete
    When I add books with ISBNs "9781449325862" to user "workflowUser123" collection
    Then the books should be added to collection successfully
    When I replace book "9781449325862" with "9781449331818" for user "workflowUser123"
    Then the book should be replaced successfully
    When I delete book "9781449331818" from user "workflowUser123" collection
    Then the book should be deleted from collection

  @Regression @IntegrationTest @WorkflowTest
  Scenario: Add multiple books and delete all
    When I add books with ISBNs "9781449325862,9781449331818,9781449337711" to user "bulkUser123" collection
    Then the books should be added to collection successfully
    When I delete all books from user "bulkUser123" collection
    Then all books should be deleted from collection

  @Regression @IntegrationTest @BookCatalog
  Scenario: Verify catalog integrity after collection operations
    When I retrieve all books from the bookstore
    Then I should receive a list of available books
    When I add books with ISBNs "9781449325862" to user "catalogUser123" collection
    Then the books should be added to collection successfully
    When I retrieve all books from the bookstore
    Then I should receive a list of available books
    And the bookstore should contain at least 8 books

  # ==================== DATA-DRIVEN TESTS ====================

  @Regression @GetAPI @BookDetails @DataDriven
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
      | 9781491904244 |
      | 9781491950296 |

  @Regression @PostAPI @BookCollection @DataDriven
  Scenario Outline: Add different books to collection
    When I add books with ISBNs "<isbn>" to user "dataUser123" collection
    Then the books should be added to collection successfully
    And the bookstore API response status should be 201

    Examples:
      | isbn          |
      | 9781449325862 |
      | 9781449331818 |
      | 9781449337711 |

  # ==================== PERFORMANCE TESTS ====================

  @Smoke @PerformanceTest @BookStoreResource
  Scenario: Verify bookstore API response times
    When I retrieve all books from the bookstore
    Then the bookstore response time should be acceptable
    When I get book details for ISBN "9781449325862"
    Then the bookstore response time should be acceptable
    When I get book details for ISBN "9781449331818"
    Then the bookstore response time should be acceptable

  @Regression @PerformanceTest @BookCollection
  Scenario: Verify collection operations response times
    When I add books with ISBNs "9781449325862" to user "perfUser123" collection
    Then the bookstore response time should be acceptable
    When I delete book "9781449325862" from user "perfUser123" collection
    Then the bookstore response time should be acceptable

  # ==================== DATA VALIDATION TESTS ====================

  @Regression @DataValidation @BookDetails
  Scenario: Validate complete book details structure
    When I get book details for ISBN "9781449325862"
    Then I should receive complete book details
    And the bookstore API response status should be 200

  @Regression @DataValidation @BookCatalog
  Scenario: Validate books array contains valid data
    When I retrieve all books from the bookstore
    Then I should receive a list of available books
    And the bookstore should contain at least 8 books

  @Regression @DataValidation @BookCollection
  Scenario: Validate add books response structure
    When I add books with ISBNs "9781449325862" to user "validationUser123" collection
    Then the books should be added to collection successfully
    And the bookstore API response status should be 201

  # ==================== EDGE CASE TESTS ====================

  @Regression @EdgeCase @BookCollection
  Scenario: Add maximum number of books to collection
    When I add books with ISBNs "9781449325862,9781449331818,9781449337711,9781449365035,9781491904244,9781491950296" to user "maxUser123" collection
    Then the books should be added to collection successfully

  @Regression @EdgeCase @BookDetails
  Scenario: Get book details with special ISBN format
    When I get book details for ISBN "9781449325862"
    Then I should receive complete book details