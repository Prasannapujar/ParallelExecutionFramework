package com.automation.stepdefinitions.api;




import io.cucumber.java.en.*;
import io.restassured.response.Response;
import org.automation.api.ApiClient;
import org.automation.api.ApiConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Step definitions specifically for BookStore API endpoints
 * This class handles all bookstore-related API operations including:
 * - Retrieving books catalog
 * - Getting individual book details
 * - Managing user book collections
 * - Adding/removing books from collections
 *
 * Resource-specific step definitions provide better organization and make it
 * easier to maintain tests as the API grows.
 */
public class BookStoreAPISteps {
    private static final Logger logger = LoggerFactory.getLogger(BookStoreAPISteps.class);
    private final ApiClient apiClient;

    // Local state management for bookstore operations
    private Response lastResponse;
    private List<String> bookIsbnList;
    private String selectedBookIsbn;
    private int totalBooksCount;

    public BookStoreAPISteps() {
        this.apiClient = new ApiClient();
        this.bookIsbnList = new ArrayList<>();
        logger.debug("BookStoreAPISteps initialized");
    }

    /**
     * Retrieves all books from the bookstore catalog
     */
    @When("I retrieve all books from the bookstore")
    public void i_retrieve_all_books_from_the_bookstore() {
        lastResponse = apiClient.get(ApiConstants.BOOKS);

        // Store book ISBNs for later use
        if (lastResponse.getStatusCode() == 200) {
            List<String> isbns = lastResponse.jsonPath().getList("books.isbn");
            if (isbns != null) {
                bookIsbnList.addAll(isbns);
                totalBooksCount = isbns.size();
                logger.info("Retrieved {} books from bookstore", totalBooksCount);
            }
        }
    }

    /**
     * Verifies the bookstore returns a list of books
     */
    @Then("I should receive a list of available books")
    public void i_should_receive_a_list_of_available_books() {
        assertThat(lastResponse.getStatusCode())
                .as("Books retrieval should return 200")
                .isEqualTo(200);

        List<?> books = lastResponse.jsonPath().getList("books");
        assertThat(books)
                .as("Response should contain books array")
                .isNotNull()
                .isNotEmpty();

        // Verify each book has required fields
        assertThat(lastResponse.jsonPath().getList("books.isbn"))
                .as("All books should have ISBN")
                .isNotEmpty()
                .allMatch(isbn -> isbn != null && !isbn.toString().isEmpty());

        assertThat(lastResponse.jsonPath().getList("books.title"))
                .as("All books should have title")
                .isNotEmpty()
                .allMatch(title -> title != null && !title.toString().isEmpty());

        logger.info("Book list validation successful");
    }

    /**
     * Retrieves details of a specific book by ISBN
     */
    @When("I get book details for ISBN {string}")
    public void i_get_book_details_for_isbn(String isbn) {
        selectedBookIsbn = isbn;
        lastResponse = apiClient.get(ApiConstants.BOOK_ISBN + isbn);

        logger.info("Retrieved book details for ISBN: {}", isbn);
    }

    /**
     * Verifies book details are returned correctly
     */
    @Then("I should receive complete book details")
    public void i_should_receive_complete_book_details() {
        assertThat(lastResponse.getStatusCode())
                .as("Book details retrieval should return 200")
                .isEqualTo(200);

        // Verify essential book fields
        assertThat(lastResponse.jsonPath().getString("isbn"))
                .as("Book should have ISBN")
                .isNotNull()
                .isNotEmpty();

        assertThat(lastResponse.jsonPath().getString("title"))
                .as("Book should have title")
                .isNotNull()
                .isNotEmpty();

        assertThat(lastResponse.jsonPath().getString("author"))
                .as("Book should have author")
                .isNotNull()
                .isNotEmpty();

        assertThat(lastResponse.jsonPath().getString("publisher"))
                .as("Book should have publisher")
                .isNotNull();

        logger.info("Book details validation successful");
    }

    /**
     * Adds multiple books to user's collection
     */
    @When("I add books with ISBNs {string} to user {string} collection")
    public void i_add_books_to_user_collection(String isbns, String userId) {
        String[] isbnArray = isbns.split(",");
        StringBuilder isbnList = new StringBuilder();

        for (int i = 0; i < isbnArray.length; i++) {
            String isbn = isbnArray[i].trim();
            if (i > 0) isbnList.append(",");
            isbnList.append(String.format("{\"isbn\": \"%s\"}", isbn));
        }

        String requestBody = String.format("""
            {
              "userId": "%s",
              "collectionOfIsbns": [%s]
            }
            """, userId, isbnList.toString());

        apiClient.setBasicAuth("testUser", "Test@123");
        apiClient.setBody(requestBody);
        lastResponse = apiClient.post("/BookStore/v1/Books");

        logger.info("Added {} books to user collection: {}", isbnArray.length, userId);
    }

    /**
     * Verifies books were added to collection successfully
     */
    @Then("the books should be added to collection successfully")
    public void the_books_should_be_added_to_collection_successfully() {
        assertThat(lastResponse.getStatusCode())
                .as("Adding books should return 201")
                .isEqualTo(201);

        assertThat(lastResponse.jsonPath().getList("books"))
                .as("Response should contain added books")
                .isNotNull()
                .isNotEmpty();

        logger.info("Books addition to collection verified successfully");
    }

    /**
     * Updates a book in user's collection (replace one book with another)
     */
    @When("I replace book {string} with {string} for user {string}")
    public void i_replace_book_in_collection(String oldIsbn, String newIsbn, String userId) {
        String requestBody = String.format("""
            {
              "userId": "%s",
              "isbn": "%s"
            }
            """, userId, newIsbn);

        apiClient.setBasicAuth("testUser", "Test@123");
        apiClient.setBody(requestBody);
        lastResponse = apiClient.put("/BookStore/v1/Books/" + oldIsbn);

        logger.info("Replaced book {} with {} for user: {}", oldIsbn, newIsbn, userId);
    }

    /**
     * Verifies book replacement was successful
     */
    @Then("the book should be replaced successfully")
    public void the_book_should_be_replaced_successfully() {
        assertThat(lastResponse.getStatusCode())
                .as("Book replacement should return 200")
                .isEqualTo(200);

        logger.info("Book replacement verified successfully");
    }

    /**
     * Deletes a specific book from user's collection
     */
    @When("I delete book {string} from user {string} collection")
    public void i_delete_book_from_user_collection(String isbn, String userId) {
        String requestBody = String.format("""
            {
              "isbn": "%s",
              "userId": "%s"
            }
            """, isbn, userId);

        apiClient.setBasicAuth("testUser", "Test@123");
        apiClient.setBody(requestBody);
        lastResponse = apiClient.delete(ApiConstants.BOOK);

        logger.info("Deleted book {} from user collection: {}", isbn, userId);
    }

    /**
     * Verifies book deletion was successful
     */
    @Then("the book should be deleted from collection")
    public void the_book_should_be_deleted_from_collection() {
        assertThat(lastResponse.getStatusCode())
                .as("Book deletion should return 204 or 200")
                .isIn(200, 204);

        logger.info("Book deletion from collection verified successfully");
    }

    /**
     * Deletes all books from user's collection
     */
    @When("I delete all books from user {string} collection")
    public void i_delete_all_books_from_user_collection(String userId) {
        apiClient.setBasicAuth("testUser", "Test@123");
        lastResponse = apiClient.delete("/BookStore/v1/Books?UserId=" + userId);

        logger.info("Deleted all books from user collection: {}", userId);
    }

    /**
     * Verifies all books deletion was successful
     */
    @Then("all books should be deleted from collection")
    public void all_books_should_be_deleted_from_collection() {
        assertThat(lastResponse.getStatusCode())
                .as("Deleting all books should return 204")
                .isEqualTo(204);

        logger.info("All books deletion verified successfully");
    }

    /**
     * Attempts to get book with invalid ISBN
     */
    @When("I attempt to get book with invalid ISBN {string}")
    public void i_attempt_to_get_book_with_invalid_isbn(String invalidIsbn) {
        lastResponse = apiClient.get("/BookStore/v1/Book?ISBN=" + invalidIsbn);
        logger.info("Attempted to get book with invalid ISBN: {}", invalidIsbn);
    }

    /**
     * Verifies invalid ISBN error response
     */
    @Then("I should receive book not found error")
    public void i_should_receive_book_not_found_error() {
        assertThat(lastResponse.getStatusCode())
                .as("Invalid ISBN should return 400")
                .isEqualTo(400);

        assertThat(lastResponse.jsonPath().getString("code"))
                .as("Error code should indicate ISBN not available")
                .isEqualTo("1205");

        assertThat(lastResponse.jsonPath().getString("message"))
                .as("Error message should mention ISBN not available")
                .contains("ISBN supplied is not available");

        logger.info("Invalid ISBN error verified successfully");
    }

    /**
     * Verifies the number of books in catalog
     */
    @Then("the bookstore should contain at least {int} books")
    public void the_bookstore_should_contain_at_least_books(int minimumCount) {
        List<?> books = lastResponse.jsonPath().getList("books");

        assertThat(books.size())
                .as("Bookstore should contain minimum number of books")
                .isGreaterThanOrEqualTo(minimumCount);

        logger.info("Book count validation successful: {} books found", books.size());
    }

    /**
     * Verifies specific book exists in catalog
     */
    @Then("the book with ISBN {string} should exist in catalog")
    public void the_book_with_isbn_should_exist_in_catalog(String isbn) {
        assertThat(lastResponse.jsonPath().getString("isbn"))
                .as("Retrieved book ISBN should match requested ISBN")
                .isEqualTo(isbn);

        logger.info("Book existence verified for ISBN: {}", isbn);
    }

    /**
     * Common bookstore API response verification
     */
    @Then("the bookstore API response status should be {int}")
    public void the_bookstore_api_response_status_should_be(int expectedStatus) {
        assertThat(lastResponse.getStatusCode())
                .as("BookStore API response status should match")
                .isEqualTo(expectedStatus);
    }

    /**
     * Verifies response time for bookstore operations
     */
    @Then("the bookstore response time should be acceptable")
    public void the_bookstore_response_time_should_be_acceptable() {
        long responseTime = lastResponse.getTime();

        assertThat(responseTime)
                .as("BookStore API response time should be under 3 seconds")
                .isLessThan(3000L);

        logger.info("BookStore response time: {}ms", responseTime);
    }
}