package com.automation.stepdefinitions.ui;


import io.cucumber.java.en.*;
import org.automation.pages.HomePage;
import org.automation.utils.DriverManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Step definitions specifically for Home Page interactions
 * This class demonstrates constructor-based page object initialization,
 * creating a clean, self-contained approach to managing page dependencies
 */
public class HomePageSteps {
    private static final Logger logger = LoggerFactory.getLogger(HomePageSteps.class);
    private final HomePage homePage;

    /**
     * Constructor initializes the HomePage directly
     * This approach makes dependencies explicit and reduces complexity
     * compared to using a service locator pattern
     */
    public HomePageSteps() {
        // Initialize the page object directly in constructor
        // This creates a direct relationship between this step definition class
        // and the specific page it's designed to work with
        this.homePage = new HomePage(DriverManager.getDriver());
        logger.debug("HomePageSteps initialized with direct HomePage instance");
    }

    /**
     * Navigation step to DemoQA home page
     * Notice how we now use our direct homePage reference instead of
     * going through a context object - this makes the code more readable
     */
    @Given("I navigate to the DemoQA home page")
    public void i_navigate_to_the_demo_qa_home_page() {
        homePage.navigateToHomePage();
        logger.info("Successfully navigated to DemoQA home page");
    }

    /**
     * Verification step to ensure home page is properly loaded
     * The direct page reference makes it immediately clear which page
     * we're validating, improving code readability
     */
    @Then("I should see the DemoQA home page")
    public void i_should_see_the_demo_qa_home_page() {
        assertThat(homePage.isHomePageDisplayed())
                .as("Home page should be displayed with all key elements visible")
                .isTrue();
        logger.info("Home page verification successful");
    }

    /**
     * Generic step for clicking on different cards on the home page
     * This method demonstrates how constructor initialization simplifies
     * the step definition logic by removing context management overhead
     */
    @When("I click on the {string} card")
    public void i_click_on_the_card(String cardName) {
        logger.debug("Attempting to click on card: {}", cardName);

        // The switch statement becomes cleaner when we have direct page access
        // Each method call is straightforward and doesn't require context navigation
        switch (cardName.toLowerCase().trim()) {
            case "elements":
                homePage.clickElementsCard();
                break;
            case "forms":
                homePage.clickFormsCard();
                break;
            case "alerts":
            case "alerts, frame & windows":
            case "alerts frame windows":
                homePage.clickAlertsCard();
                break;
            case "widgets":
                homePage.clickWidgetsCard();
                break;
            case "interactions":
                homePage.clickInteractionsCard();
                break;
            case "book store":
            case "book store application":
            case "bookstore":
                homePage.clickBookStoreCard();
                break;
            default:
                logger.error("Unknown card name provided: {}", cardName);
                throw new IllegalArgumentException("Unknown card: " + cardName +
                        ". Supported cards: Elements, Forms, Alerts, Widgets, Interactions, Book Store");
        }

        logger.info("Successfully clicked on {} card", cardName);
    }

    /**
     * Page title verification step
     * Direct page access makes this verification more straightforward
     * and eliminates any ambiguity about which page we're checking
     */
    @Then("the page title should contain {string}")
    public void the_page_title_should_contain(String expectedTitle) {
        String actualTitle = homePage.getPageTitle();

        // Using case-insensitive comparison for more robust matching
        assertThat(actualTitle.toLowerCase())
                .as("Page title should contain expected text. Actual title: " + actualTitle)
                .contains(expectedTitle.toLowerCase());

        logger.info("Page title verification successful. Expected: '{}', Actual: '{}'",
                expectedTitle, actualTitle);
    }

    /**
     * Alternative home page verification using page title
     * This step demonstrates how constructor initialization makes
     * multiple verification approaches more manageable
     */
    @Then("I should be on the DemoQA home page")
    public void i_should_be_on_the_demo_qa_home_page() {
        String currentTitle = homePage.getPageTitle();
        assertThat(currentTitle)
                .as("Should be on DemoQA home page")
                .containsIgnoringCase("ToolsQA");

        // Double verification using both title and visual elements
        // Both calls use the same direct page reference, maintaining consistency
        assertThat(homePage.isHomePageDisplayed())
                .as("Home page elements should be visible")
                .isTrue();

        logger.info("Confirmed user is on DemoQA home page");
    }

    /**
     * Additional step to demonstrate the benefits of direct initialization
     * When you need to perform multiple operations on the same page,
     * the direct reference approach becomes very clean and readable
     */
    @When("I verify all home page cards are displayed")
    public void i_verify_all_home_page_cards_are_displayed() {
        // This type of multi-step validation becomes much cleaner
        // when you have direct access to the page object
        assertThat(homePage.isHomePageDisplayed())
                .as("Home page should be fully loaded")
                .isTrue();

        String pageTitle = homePage.getPageTitle();
        assertThat(pageTitle)
                .as("Page should have proper title")
                .isNotEmpty();

        logger.info("Comprehensive home page validation completed successfully");
    }
}