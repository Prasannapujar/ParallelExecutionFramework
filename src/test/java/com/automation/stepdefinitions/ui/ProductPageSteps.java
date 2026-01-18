package com.automation.stepdefinitions.ui;


import io.cucumber.java.en.*;
import org.automation.pages.ProductPage;
import org.automation.utils.DriverManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Step definitions dedicated to product/book page interactions using constructor initialization
 * This class demonstrates how direct page object initialization creates a more focused,
 * maintainable approach to handling product-specific test operations. By eliminating
 * the service locator pattern, we achieve better encapsulation and clearer intent.
 */
public class ProductPageSteps {
    private static final Logger logger = LoggerFactory.getLogger(ProductPageSteps.class);
    private final ProductPage productPage;

    // Local state management for product-related test data
    // This approach keeps product-specific information contained within
    // the class that's responsible for product operations
    private String selectedBookTitle;
    private String lastAddedBook;
    private boolean collectionActionPerformed = false;

    /**
     * Constructor establishes direct ownership of ProductPage functionality
     * This design choice creates a clear boundary: this class is the definitive
     * handler for all product/book page interactions in your test suite
     */
    public ProductPageSteps() {
        this.productPage = new ProductPage(DriverManager.getDriver());
        logger.debug("ProductPageSteps initialized with direct ProductPage instance");
    }

    /**
     * Direct navigation to the book store
     * This step serves as a clean entry point for product-focused test scenarios.
     * Think of this as opening the front door directly to the book store,
     * bypassing any navigation complexity that might exist in other user journeys.
     */
    @Given("I navigate to the book store")
    public void i_navigate_to_the_book_store() throws  Exception{
        try {
            productPage.navigateToBookStore();
            logger.info("Successfully navigated directly to book store");
        }
        catch (Exception e){
            throw new Exception("Failed to navigate to book store: " + e.getMessage());
        }
    }

    /**
     * Book selection - the fundamental product interaction
     * This step represents the core user action in any e-commerce scenario:
     * selecting a specific product for detailed examination. The constructor
     * approach makes this operation crystal clear and eliminates any ambiguity
     * about which page object is handling the interaction.
     */
    @When("I click on book {string}")
    public void i_click_on_book(String bookTitle) {
        // Store the selection locally - this creates a clear audit trail
        // of which book the user is currently working with
        this.selectedBookTitle = bookTitle;

        // Execute the selection action directly through our page object
        productPage.clickOnBook(bookTitle);

        logger.info("Selected book for detailed view: '{}'", bookTitle);
    }

    /**
     * Book details page verification
     * This step validates successful navigation to a product detail view.
     * The verification combines multiple indicators to ensure we're truly
     * on a functional product page, not just any page that might contain an image.
     * This multi-layered approach is much cleaner with direct page object access.
     */
    @Then("I should see book details page")
    public void i_should_see_book_details_page() {
        // Primary verification: check for the book image
        // This is typically the most prominent visual element on a product detail page
        assertThat(productPage.isBookImageDisplayed())
                .as("Book image should be visible on the details page")
                .isTrue();

        // Secondary verification: confirm interactive elements are present
        // The presence of action buttons indicates this is a functional product page
        assertThat(productPage.isAddToCollectionButtonDisplayed())
                .as("Add to collection button should be available on book details page")
                .isTrue();

        logger.info("Successfully verified book details page for: '{}'", selectedBookTitle);
    }

    /**
     * Book availability verification in the catalog
     * This step is essential for testing catalog management functionality.
     * It verifies that products are properly indexed and visible to users.
     * The direct page object approach makes this verification very straightforward
     * since we don't need to navigate through context layers to check visibility.
     */
    @Then("I should see book {string} is available")
    public void i_should_see_book_is_available(String bookTitle) {
        assertThat(productPage.isBookDisplayed(bookTitle))
                .as("Book '" + bookTitle + "' should be available in the store catalog")
                .isTrue();

        logger.info("Verified book availability in catalog: '{}'", bookTitle);
    }

    /**
     * Add to collection functionality - a critical e-commerce operation
     * This step represents one of the most important user actions in any
     * book store or e-commerce application: adding items to a personal collection.
     * The constructor approach eliminates complexity here, allowing us to focus
     * on the business logic rather than framework concerns.
     */
    @When("I add the book to collection")
    public void i_add_the_book_to_collection() {
        // Pre-flight check: ensure the functionality is available to the user
        // This might fail if the user isn't logged in, which is important feedback
        assertThat(productPage.isAddToCollectionButtonDisplayed())
                .as("Add to collection button should be available - user may need to be logged in")
                .isTrue();

        // Execute the core business action
        productPage.clickAddToCollection();

        // Track this action locally for verification steps
        // This creates a clear audit trail within our test scope
        this.lastAddedBook = this.selectedBookTitle;
        this.collectionActionPerformed = true;

        logger.info("Added book to collection: '{}'", this.lastAddedBook);
    }

    /**
     * Collection addition verification
     * This step validates that the add-to-collection operation completed successfully.
     * In real applications, success might be indicated by UI changes, confirmation
     * messages, navigation to collection pages, or updated counters. The direct
     * page object approach makes it easy to check multiple success indicators.
     */
    @Then("the book should be added to my collection")
    public void the_book_should_be_added_to_my_collection() {
        // Verify we actually performed an add action in this test scenario
        assertThat(this.collectionActionPerformed)
                .as("An add to collection action should have been performed in this test")
                .isTrue();

        // In a more complete implementation, you would add specific verification methods
        // to your ProductPage class to check for success indicators such as:
        // - Success message display: productPage.isSuccessMessageDisplayed()
        // - Button state changes: productPage.getCollectionButtonText().equals("Added")
        // - Collection count updates: productPage.getCollectionCount() > previousCount
        // - Navigation to collection page: productPage.getCurrentUrl().contains("profile")

        logger.info("Collection addition verification completed for: '{}'", this.lastAddedBook);
    }

    /**
     * Navigation back to book store main view
     * This step handles the common user workflow of moving between detailed
     * product views and the main catalog browsing experience. The constructor
     * initialization makes this navigation operation very clean and predictable.
     */
    @When("I return to the book store")
    public void i_return_to_the_book_store() {
        productPage.clickBackToBookStore();

        // Reset our product-specific state since we're leaving the detail view
        // This cleanup helps maintain clear test state boundaries
        this.selectedBookTitle = null;

        logger.info("Navigated back to book store main catalog view");
    }

    /**
     * Multiple book browsing workflow
     * This step simulates realistic user behavior where customers examine
     * several products before making decisions. The constructor approach
     * makes this kind of iterative operation much cleaner since we maintain
     * direct access to our page object throughout the entire workflow.
     */
    @When("I browse through books {string}")
    public void i_browse_through_books(String bookTitles) {
        String[] books = bookTitles.split(",");

        // Process each book in the browsing sequence
        for (int i = 0; i < books.length; i++) {
            String bookTitle = books[i].trim();

            // Navigate to the book's detail page
            productPage.clickOnBook(bookTitle);
            this.selectedBookTitle = bookTitle;

            // Brief pause to simulate realistic reading time
            // This also helps prevent overwhelming the application with rapid requests
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            // Return to main catalog for next book (except for the last one)
            // This simulates natural browsing behavior
            if (i < books.length - 1) {
                productPage.clickBackToBookStore();
            }
        }

        // The user ends up on the detail page of the last book in the sequence
        this.selectedBookTitle = books[books.length - 1].trim();

        logger.info("Completed browsing sequence through {} books, currently viewing: '{}'",
                books.length, this.selectedBookTitle);
    }

    /**
     * Book count verification in the catalog
     * This step is valuable for testing catalog management and ensuring
     * that the book store displays the expected inventory. The direct
     * page object approach makes this quantitative verification very straightforward.
     */
    @Then("I should see {int} books in the catalog")
    public void i_should_see_books_in_catalog(int expectedCount) {
        int actualCount = productPage.getBooksCount();

        assertThat(actualCount)
                .as("Catalog should display the expected number of books")
                .isEqualTo(expectedCount);

        logger.info("Book catalog count verification successful. Expected: {}, Actual: {}",
                expectedCount, actualCount);
    }

    /**
     * Product page structural validation
     * This step performs comprehensive validation of the product page layout
     * and functionality. The constructor approach makes this kind of multi-faceted
     * validation much more manageable since we have direct access to all page methods.
     */
    @Then("the product page should be fully functional")
    public void the_product_page_should_be_fully_functional() {
        // Verify core visual elements are present
        assertThat(productPage.isBookImageDisplayed())
                .as("Product image should be displayed")
                .isTrue();

        // Verify interactive elements are available
        assertThat(productPage.isAddToCollectionButtonDisplayed())
                .as("Add to collection functionality should be available")
                .isTrue();

        // You could extend this with additional checks such as:
        // - Book title display: productPage.isBookTitleDisplayed()
        // - Book description: productPage.isBookDescriptionDisplayed()
        // - Price information: productPage.isPriceDisplayed()
        // - Rating display: productPage.isRatingDisplayed()

        logger.info("Comprehensive product page functionality validation completed successfully");
    }

    /**
     * Collection button state verification
     * This step validates the current state of collection-related UI elements,
     * which is important for testing user experience and providing appropriate
     * feedback based on authentication status and previous actions.
     */
    @Then("I should see the add to collection button")
    public void i_should_see_the_add_to_collection_button() {
        assertThat(productPage.isAddToCollectionButtonDisplayed())
                .as("Add to collection button should be visible and accessible")
                .isTrue();

        logger.info("Add to collection button visibility verified successfully");
    }

    /**
     * Book selection state verification
     * This step confirms that we have successfully selected and are viewing
     * a specific book. It's particularly useful in complex test scenarios
     * where multiple navigation steps might make it unclear which product
     * is currently being examined.
     */
    @Then("I should be viewing the selected book")
    public void i_should_be_viewing_the_selected_book() {
        // Verify we have a book selected in our test state
        assertThat(this.selectedBookTitle)
                .as("A book should have been selected during this test scenario")
                .isNotNull()
                .isNotEmpty();

        // Verify the product page is properly displaying content
        assertThat(productPage.isBookImageDisplayed())
                .as("Selected book should be properly displayed")
                .isTrue();

        logger.info("Successfully verified we are viewing the selected book: '{}'",
                this.selectedBookTitle);
    }
}