package com.automation.stepdefinitions.ui;


import io.cucumber.java.en.*;
import org.automation.pages.CartPage;
import org.automation.utils.DriverManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Step definitions focused on cart/profile page interactions using constructor initialization
 * This class demonstrates how the direct page object approach creates cleaner code for
 * managing user collections, profile operations, and cart-like functionality. By eliminating
 * the context service locator pattern, we achieve more focused and maintainable test code.
 */
public class CartPageSteps {
    private static final Logger logger = LoggerFactory.getLogger(CartPageSteps.class);
    private final CartPage cartPage;

    // Local state management for cart/profile operations
    // This approach keeps profile-specific test data contained within the class
    // that's responsible for profile operations, creating better encapsulation
    private String lastSearchedBook;
    private int previousBookCount;
    private boolean deleteOperationPerformed = false;

    /**
     * Constructor creates direct ownership of CartPage functionality
     * This design establishes a clear contract: this class is the definitive
     * authority for all cart, profile, and collection-related test operations.
     * The direct initialization eliminates the overhead of context navigation
     * that can obscure the actual business logic being tested.
     */
    public CartPageSteps() {
        this.cartPage = new CartPage(DriverManager.getDriver());
        logger.debug("CartPageSteps initialized with direct CartPage instance");
    }

    /**
     * Direct navigation to user profile/collection page
     * This step provides immediate access to the user's personal book collection,
     * which is essential for testing personalization features and collection management.
     * The constructor approach makes this navigation operation completely transparent
     * about which page object is handling the interaction.
     */
    @Given("I navigate to the profile page")
    public void i_navigate_to_the_profile_page() {
        cartPage.navigateToProfile();

        // Capture initial state for comparison in subsequent operations
        // This baseline helps us validate changes made during the test scenario
        this.previousBookCount = cartPage.getBooksCountInProfile();

        logger.info("Successfully navigated to profile page, current collection size: {}",
                this.previousBookCount);
    }

    /**
     * Profile page visibility verification
     * This step ensures the user has successfully reached their personal profile area.
     * It's particularly important in applications where profile access requires
     * authentication or special permissions. The direct page object access makes
     * this verification immediate and unambiguous.
     */
    @Then("I should see the profile page")
    public void i_should_see_the_profile_page() {
        assertThat(cartPage.isProfilePageDisplayed())
                .as("Profile page should be properly loaded and accessible")
                .isTrue();

        logger.info("Profile page visibility verification successful");
    }

    /**
     * Profile-specific book search functionality
     * This step demonstrates search within the user's personal collection,
     * which is different from searching the entire catalog. The constructor
     * initialization approach makes it clear we're working specifically with
     * profile-scoped search functionality, not general search operations.
     */
    @When("I search for {string} in profile")
    public void i_search_for_in_profile(String bookName) {
        // Store the search term locally for verification steps
        // This creates a clear audit trail of what was searched for
        this.lastSearchedBook = bookName;

        // Execute the profile-specific search operation
        cartPage.searchInProfile(bookName);

        logger.info("Performed search within profile collection for: '{}'", bookName);
    }

    /**
     * Collection book presence verification
     * This step validates that specific books exist in the user's personal collection.
     * It's a fundamental operation for testing collection management features.
     * The direct page object approach eliminates any ambiguity about which
     * collection scope we're validating - we know it's the user's profile collection.
     */
    @Then("I should see {string} in my collection")
    public void i_should_see_in_my_collection(String bookTitle) {
        assertThat(cartPage.isBookInProfile(bookTitle))
                .as("Book '" + bookTitle + "' should be present in user's collection")
                .isTrue();

        logger.info("Verified presence of book in collection: '{}'", bookTitle);
    }

    /**
     * Comprehensive collection removal operation
     * This step handles bulk deletion of all books from the user's collection.
     * It represents a significant user action that requires confirmation, making
     * it perfect for testing modal interactions and bulk operations. The constructor
     * approach makes the multi-step operation (delete + confirm) very clean to implement.
     */
    @When("I delete all books from profile")
    public void i_delete_all_books_from_profile() {
        // Capture the initial state before deletion for validation purposes
        this.previousBookCount = cartPage.getBooksCountInProfile();

        // Execute the bulk deletion operation
        cartPage.clickDeleteAllBooks();

        // Handle the confirmation modal - this is critical for bulk operations
        // The direct page object access makes modal handling straightforward
        cartPage.clickOkInModal();

        // Mark that we performed a destructive operation
        // This helps subsequent verification steps understand the expected state
        this.deleteOperationPerformed = true;

        logger.info("Executed bulk deletion of {} books from profile collection",
                this.previousBookCount);
    }

    /**
     * Empty collection state verification
     * This step validates that collection deletion operations completed successfully.
     * It checks for both the absence of content and the presence of appropriate
     * "empty state" messaging. The constructor initialization makes these
     * multi-faceted verifications much more manageable.
     */
    @Then("I should see no books in profile")
    public void i_should_see_no_books_in_profile() {
        // Primary verification: check for explicit "no content" messaging
        assertThat(cartPage.isNoRowsFoundMessageDisplayed())
                .as("No books message should be displayed for empty collection")
                .isTrue();

        // Secondary verification: confirm the actual count is zero
        // This double-check ensures UI state matches the actual data state
        int currentBookCount = cartPage.getBooksCountInProfile();
        assertThat(currentBookCount)
                .as("Book count should be zero after deletion")
                .isEqualTo(0);

        // If we performed a delete operation, verify it had the expected impact
        if (this.deleteOperationPerformed && this.previousBookCount > 0) {
            logger.info("Successfully verified collection deletion: {} books removed",
                    this.previousBookCount);
        } else {
            logger.info("Verified empty collection state");
        }
    }

    /**
     * Specific collection size verification
     * This step validates exact counts in the user's collection, which is
     * essential for testing collection management accuracy. The constructor
     * approach makes this quantitative verification very straightforward
     * since we have direct access to all counting methods.
     */
    @Then("I should see {int} books in my collection")
    public void i_should_see_books_in_my_collection(int expectedCount) {
        int actualCount = cartPage.getBooksCountInProfile();

        assertThat(actualCount)
                .as("Collection should contain exactly the expected number of books")
                .isEqualTo(expectedCount);

        logger.info("Collection size verification successful. Expected: {}, Actual: {}",
                expectedCount, actualCount);
    }

    /**
     * Individual book deletion from collection
     * This step handles targeted removal of specific books from the collection,
     * as opposed to bulk deletion. It's important for testing granular collection
     * management where users want to remove specific items while keeping others.
     * The direct page object approach makes this surgical operation very precise.
     */
    @When("I delete book {string} from my collection")
    public void i_delete_book_from_my_collection(String bookTitle) {
        // Verify the book exists before attempting deletion
        // This prevents false failures and provides better error messaging
        assertThat(cartPage.isBookInProfile(bookTitle))
                .as("Book must be in collection before it can be deleted")
                .isTrue();

        // Capture state before deletion for verification purposes
        this.previousBookCount = cartPage.getBooksCountInProfile();

        // Execute the targeted deletion
        cartPage.deleteSpecificBook(bookTitle);

        // Handle any confirmation dialog that might appear
        // Some applications require confirmation even for individual deletions
        try {
            cartPage.clickOkInModal();
        } catch (Exception e) {
            // Modal might not appear for individual deletions - this is acceptable
            logger.debug("No confirmation modal appeared for individual book deletion");
        }

        this.deleteOperationPerformed = true;

        logger.info("Deleted specific book from collection: '{}'", bookTitle);
    }

    /**
     * Profile search functionality clearing
     * This step resets the search state within the profile, which is important
     * for testing search persistence and reset functionality. The constructor
     * approach makes this kind of state management operation very clean.
     */
    @When("I clear the profile search")
    public void i_clear_the_profile_search() {
        cartPage.clearProfileSearch();

        // Reset our search tracking since we've cleared the search
        this.lastSearchedBook = "";

        logger.info("Cleared profile search, collection should now show all books");
    }

    /**
     * Navigation to book store from profile
     * This step handles the common user workflow of moving from their personal
     * collection back to the main catalog for additional browsing or shopping.
     * The direct page object access makes this navigation operation predictable and reliable.
     */
    @When("I go to book store from profile")
    public void i_go_to_book_store_from_profile() {
        cartPage.clickGoToBookStore();

        logger.info("Navigated from profile back to main book store catalog");
    }

    /**
     * Collection management UI verification
     * This step validates that all necessary collection management tools are
     * available to the user. The constructor initialization makes this
     * comprehensive UI validation much more manageable since we have direct
     * access to all the page's verification methods without context navigation.
     */
    @Then("I should see collection management options")
    public void i_should_see_collection_management_options() {
        // Verify bulk operations are available
        assertThat(cartPage.isDeleteAllBooksButtonDisplayed())
                .as("Delete all books option should be available for collection management")
                .isTrue();

        // Verify the collection display table is present
        assertThat(cartPage.isUserBooksTableDisplayed())
                .as("Books collection table should be displayed")
                .isTrue();

        logger.info("Collection management UI verification successful");
    }

    /**
     * Collection state validation after operations
     * This step performs comprehensive validation of collection state after
     * various operations have been performed. It's particularly valuable for
     * ensuring that complex workflows leave the collection in the expected state.
     * The direct page object approach makes this multi-faceted validation elegant.
     */
    @Then("my collection should be in the correct state")
    public void my_collection_should_be_in_correct_state() {
        // Get current collection metrics
        int currentBookCount = cartPage.getBooksCountInProfile();
        boolean isEmpty = cartPage.isNoRowsFoundMessageDisplayed();

        // Validate state consistency
        // If the count is zero, we should see the "no books" message
        if (currentBookCount == 0) {
            assertThat(isEmpty)
                    .as("Empty collection should display appropriate messaging")
                    .isTrue();
        } else {
            assertThat(isEmpty)
                    .as("Non-empty collection should not display 'no books' message")
                    .isFalse();
        }

        // Log the final state for test reporting
        logger.info("Collection state validation successful. Count: {}, Empty message visible: {}",
                currentBookCount, isEmpty);
    }
}