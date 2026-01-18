package com.automation.stepdefinitions.ui;


import io.cucumber.java.en.*;
import org.automation.pages.SearchPage;
import org.automation.utils.DriverManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Step definitions dedicated to search functionality using constructor-based initialization
 * This class exemplifies the single responsibility principle by focusing exclusively
 * on search operations, while the constructor approach eliminates the complexity
 * of context management that can obscure the actual test logic
 */
public class SearchPageSteps {
    private static final Logger logger = LoggerFactory.getLogger(SearchPageSteps.class);
    private final SearchPage searchPage;

    // Local instance variables to track search state
    // This approach is cleaner than context management for search-specific data
    private String lastSearchTerm;
    private List<String> lastSearchResults;
    private int lastResultCount;

    /**
     * Constructor establishes a direct relationship with the SearchPage
     * This design choice makes it immediately clear that this class is the
     * authoritative handler for all search-related test operations
     */
    public SearchPageSteps() {
        this.searchPage = new SearchPage(DriverManager.getDriver());
        logger.debug("SearchPageSteps initialized with direct SearchPage instance");
    }

    /**
     * Core search operation step
     * The constructor initialization approach makes this step incredibly clean
     * because we can focus entirely on the search logic without context navigation
     */
    @When("I search for book {string}")
    public void i_search_for_book(String bookName) throws Exception {

        try {
            // Store search term locally - this is simpler and more direct
            // than managing it through a shared context object
            this.lastSearchTerm = bookName;

            // Execute the search - notice how direct and clear this call is
            searchPage.performSearch(bookName);

            // Capture results immediately for potential use in verification steps
            this.lastSearchResults = searchPage.getSearchResults();
            this.lastResultCount = this.lastSearchResults.size();

            logger.info("Performed search for book: '{}', found {} results", bookName, lastResultCount);
        }catch (Exception e)
        {
            logger.error("Error during search operation for book '{}': {}", bookName, e.getMessage());
            throw e; // Rethrow to ensure test failure is captured
        }

    }

    /**
     * Multiple books search step
     * This step demonstrates how constructor initialization makes complex
     * multi-step operations more manageable by eliminating context overhead
     */
    @When("I search for books {string}")
    public void i_search_for_books(String bookNames) {
        String[] books = bookNames.split(",");

        // Process each search term - the direct page access makes this loop clean
        for (int i = 0; i < books.length; i++) {
            String bookName = books[i].trim();
            searchPage.performSearch(bookName);

            // Brief pause between searches to simulate realistic user behavior
            // This is important for testing how the application handles rapid searches
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // Store the final search state
        this.lastSearchTerm = books[books.length - 1].trim();
        this.lastSearchResults = searchPage.getSearchResults();
        this.lastResultCount = this.lastSearchResults.size();

        logger.info("Completed sequential search for {} books, final results: {} items",
                books.length, lastResultCount);
    }

    /**
     * Search results verification step
     * Constructor initialization makes this verification extremely straightforward
     * because we have direct access to all the search page's validation methods
     */
    @Then("I should see search results for {string}")
    public void i_should_see_search_results_for(String bookName) throws Exception {
        try {
            // First-level verification: ensure we got some results
            org.testng.Assert.assertTrue(searchPage.hasSearchResults(),
                "Search should return results for the query: " + bookName);

            // Second-level verification: ensure results are actually relevant
            org.testng.Assert.assertTrue(searchPage.verifyPartialSearch(bookName),
                "Search results should be relevant to the search term: " + bookName);

            // Capture current state for logging and potential subsequent steps
            this.lastSearchResults = searchPage.getSearchResults();
            this.lastResultCount = this.lastSearchResults.size();

            logger.info("Search validation successful. Found {} relevant results for '{}'",
                    lastResultCount, bookName);
        } catch (Exception e) {
            logger.error("Error during search results verification for '{}': {}", bookName, e.getMessage());
            throw e; // Rethrow to ensure test failure is captured
        }
    }

    /**
     * No results verification step
     * This step is crucial for testing edge cases and ensuring proper
     * user feedback when searches don't match any content
     */
    @Then("I should see no search results")
    public void i_should_see_no_search_results() {
        // Primary verification: check for explicit "no results" messaging
        assertThat(searchPage.isNoResultsMessageDisplayed())
                .as("No results message should be displayed for invalid search terms")
                .isTrue();

        // Secondary verification: confirm results count is actually zero
        // This double-check ensures the UI state matches the actual data state
        assertThat(searchPage.getSearchResultsCount())
                .as("Search results count should be zero")
                .isEqualTo(0);

        // Update local state to reflect no results
        this.lastResultCount = 0;
        this.lastSearchResults = searchPage.getSearchResults(); // Should be empty

        logger.info("No results verification successful for search term: '{}'", lastSearchTerm);
    }

    /**
     * Specific result count verification
     * This step is valuable for testing scenarios where you expect precise
     * numbers of results, which is common in controlled test environments
     */
    @Then("I should see {int} search results")
    public void i_should_see_search_results_count(int expectedCount) {
        int actualCount = searchPage.getSearchResultsCount();

        assertThat(actualCount)
                .as("Search results count should match expected value")
                .isEqualTo(expectedCount);

        // Update local tracking to reflect verified count
        this.lastResultCount = actualCount;
        this.lastSearchResults = searchPage.getSearchResults();

        logger.info("Search result count verification successful. Expected: {}, Actual: {}",
                expectedCount, actualCount);
    }

    /**
     * Search box interaction step
     * Constructor initialization makes these granular UI operations very clean
     * since we know exactly which page element we're manipulating
     */
    @When("I clear the search box")
    public void i_clear_the_search_box() {
        searchPage.clearSearch();

        // Reset local state to reflect the cleared search
        this.lastSearchTerm = "";
        this.lastSearchResults = searchPage.getSearchResults(); // Should show all books
        this.lastResultCount = this.lastSearchResults.size();

        logger.info("Search box cleared, now showing {} total items", lastResultCount);
    }

    /**
     * Search box visibility verification
     * This structural validation becomes very straightforward with
     * direct page object access - no context navigation required
     */
    @Then("I should see the search box")
    public void i_should_see_the_search_box() {
        assertThat(searchPage.isSearchBoxDisplayed())
                .as("Search box should be visible and accessible")
                .isTrue();

        logger.info("Search box visibility verification successful");
    }

    /**
     * Search result interaction step
     * This step shows how constructor initialization makes result
     * interaction operations more direct and easier to understand
     */
    @When("I click on search result {string}")
    public void i_click_on_search_result(String bookTitle) {
        // Pre-flight validation: ensure the book appears in current results
        assertThat(searchPage.isBookInSearchResults(bookTitle))
                .as("Book should appear in search results before clicking")
                .isTrue();

        // Execute the click operation
        searchPage.clickOnSearchResult(bookTitle);

        logger.info("Clicked on search result: '{}'", bookTitle);
    }

    /**
     * Search persistence verification
     * This step validates that the search interface maintains user input
     * appropriately, which is important for user experience testing
     */
    @Then("the search box should contain {string}")
    public void the_search_box_should_contain(String expectedText) {
        String actualSearchBoxValue = searchPage.getSearchBoxValue();

        assertThat(actualSearchBoxValue)
                .as("Search box should retain the search term")
                .isEqualTo(expectedText);

        logger.info("Search box content verification successful. Contains: '{}'", expectedText);
    }

    /**
     * Advanced search quality validation
     * This step demonstrates how direct page access enables sophisticated
     * validation logic that would be cumbersome with context management
     */
    @Then("at least {int}% of search results should be relevant to {string}")
    public void search_results_relevance_validation(int minimumRelevancePercentage, String searchTerm) {
        // Use our locally stored results for efficiency
        if (this.lastSearchResults.isEmpty()) {
            logger.warn("No search results to validate relevance for term: '{}'", searchTerm);
            return;
        }

        // Calculate relevance using stream processing for clean, functional logic
        long relevantResults = this.lastSearchResults.stream()
                .filter(result -> result.toLowerCase().contains(searchTerm.toLowerCase()))
                .count();

        int actualRelevancePercentage = (int) ((relevantResults * 100) / this.lastSearchResults.size());

        assertThat(actualRelevancePercentage)
                .as("Search result relevance should meet minimum threshold")
                .isGreaterThanOrEqualTo(minimumRelevancePercentage);

        logger.info("Search relevance validation successful. {}% of {} results are relevant (minimum: {}%)",
                actualRelevancePercentage, this.lastSearchResults.size(), minimumRelevancePercentage);
    }

    /**
     * Search workflow validation step
     * This step shows how constructor initialization enables complex
     * multi-step validations that combine several page operations seamlessly
     */
    @Then("the search functionality should work correctly")
    public void the_search_functionality_should_work_correctly() {
        // Comprehensive search validation combining multiple checks
        // This type of workflow validation is much cleaner with direct page access

        // Verify search box is functional
        assertThat(searchPage.isSearchBoxDisplayed())
                .as("Search box should be accessible")
                .isTrue();

        // Verify we can retrieve current search state
        String currentSearchValue = searchPage.getSearchBoxValue();
        List<String> currentResults = searchPage.getSearchResults();

        // Log comprehensive state information
        logger.info("Search functionality validation successful. Search term: '{}', Results: {}",
                currentSearchValue, currentResults.size());
    }
}

