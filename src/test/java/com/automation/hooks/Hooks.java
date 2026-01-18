package com.automation.hooks;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.automation.utils.ConfigReader;
import org.automation.utils.DriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Cucumber Hooks using constructor-based approach without WorldContext dependency
 * This class demonstrates how hooks can be simplified when step definitions manage
 * their own state through constructor initialization rather than shared context objects.
 * This approach reduces coupling and makes the hook logic more focused on its
 * primary responsibilities: setup, teardown, and error handling.
 */
public class Hooks {
    private static final Logger logger = LoggerFactory.getLogger(Hooks.class);

    /**
     * Constructor for the hooks class
     * Since we're using constructor-based initialization in our step definitions,
     * the hooks class becomes much simpler and focuses purely on driver lifecycle
     * and test execution management without needing to manage shared state.
     */
    public Hooks() {
        logger.debug("Hooks initialized for test execution lifecycle management");
    }

    private void setupScenarioContext(Scenario scenario) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        String scenarioName = scenario.getName().replaceAll("[^a-zA-Z0-9.-]", "_") + "_" + timestamp;
        MDC.put("scenarioName", scenarioName);
        logger.info("Started scenario: {}", scenarioName);
    }

    private void clearScenarioContext() {
        MDC.remove("scenarioName");
    }

    /**
     * Setup hook for UI tests
     * This hook runs before any scenario tagged with @UI, initializing the WebDriver
     * instance that will be used by the constructor-initialized page objects.
     * The elimination of WorldContext dependency makes this setup much cleaner
     * and more focused on the core responsibility of driver initialization.
     */
    @Before("@UI")
    public void setUpUITest(Scenario scenario) {
        setupScenarioContext(scenario);
        logger.info("Starting UI test scenario: {}", scenario.getName());

        // Get browser and execution type from system properties or config
        String browser = System.getProperty("browser");
        String executionType = System.getProperty("execution.type");

        if (browser == null) {
            browser = ConfigReader.getBrowser();
        }
        if (executionType == null) {
            executionType = ConfigReader.getExecutionType();
        }

        // Initialize the driver with the specified browser
        DriverManager.setDriver(browser, executionType);

        logger.info("WebDriver initialized successfully for scenario '{}' using {} browser in {} mode",
                scenario.getName(), browser, executionType);
    }

    /**
     * Setup hook for API tests
     * This hook runs before any scenario tagged with @API. Since API tests don't
     * require WebDriver, this hook focuses on API-specific setup. The constructor-based
     * approach means API step definitions initialize their own ApiClient instances,
     * making this setup hook very lightweight.
     */
    @Before("@API")
    public void setUpAPITest(Scenario scenario) {
        setupScenarioContext(scenario);
        logger.info("Starting API test scenario: {}", scenario.getName());

        // API client initialization is handled by the API step definitions constructor
        // This hook can focus on API-specific configuration or logging
        logger.debug("API test environment prepared for scenario: {}", scenario.getName());
    }

    /**
     * Teardown hook for UI tests
     * This hook runs after any scenario tagged with @UI, handling WebDriver cleanup
     * and screenshot capture for failed tests. The constructor-based approach means
     * we don't need to clean up shared context objects, making teardown simpler
     * and more focused on driver lifecycle management.
     */
    @After("@UI")
    public void tearDownUITest(Scenario scenario) {
        try {
            // Capture screenshot for failed scenarios before closing the driver
            // This provides valuable debugging information for test failures
            if (scenario.isFailed()) {
                takeScreenshot(scenario);
            }

            // Clean up the WebDriver instance
            // The constructor-based approach means page objects don't hold driver references
            // beyond their lifecycle, so we just need to clean up the ThreadLocal driver
            if (DriverManager.getDriver() != null) {
                DriverManager.quitDriver();
                logger.info("WebDriver cleanup completed for scenario: {}", scenario.getName());
            }

        } catch (Exception e) {
            logger.error("Error during UI test teardown for scenario '{}': {}",
                    scenario.getName(), e.getMessage());
        } finally {
            clearScenarioContext();
            logger.info("Completed UI test scenario: {} (Status: {})",
                    scenario.getName(), scenario.getStatus());
        }
    }

    /**
     * Teardown hook for API tests
     * This hook runs after any scenario tagged with @API. Since API tests don't
     * use WebDriver and the constructor-based step definitions manage their own
     * ApiClient instances, this teardown is very lightweight and focuses on
     * logging and any API-specific cleanup that might be needed.
     */
    @After("@API")
    public void tearDownAPITest(Scenario scenario) {
        // API client cleanup is handled automatically by the step definition instances
        // This hook can focus on API-specific cleanup or reporting

        logger.info("Completed API test scenario: {} (Status: {})",
                scenario.getName(), scenario.getStatus());

        // If there were any persistent API state changes, they could be cleaned up here
        // For example: logout operations, cleanup of created test data, etc.
    }

    /**
     * Screenshot capture utility method
     * This method handles screenshot capture for failed UI tests, providing
     * valuable debugging information. The method is unchanged from the original
     * implementation since it directly uses the DriverManager, which works
     * perfectly with the constructor-based approach.
     */
    private void takeScreenshot(Scenario scenario) {
        try {
            if (DriverManager.getDriver() != null) {
                // Capture screenshot as bytes for embedding in the Cucumber report
                TakesScreenshot screenshot = (TakesScreenshot) DriverManager.getDriver();
                byte[] screenshotBytes = screenshot.getScreenshotAs(OutputType.BYTES);

                // Attach screenshot to the scenario for reporting
                // This creates a visual record of the failure state
                scenario.attach(screenshotBytes, "image/png", "Screenshot-" + scenario.getName());

                logger.info("Screenshot captured successfully for failed scenario: {}", scenario.getName());
            } else {
                logger.warn("Cannot capture screenshot - WebDriver is not available for scenario: {}",
                        scenario.getName());
            }
        } catch (Exception e) {
            logger.error("Failed to capture screenshot for scenario '{}': {}",
                    scenario.getName(), e.getMessage());
        }
    }

    /**
     * Global setup hook that runs before all tests
     * This hook can be used for one-time setup operations that need to happen
     * before any tests run. The constructor-based approach makes this global
     * setup very focused since individual test concerns are handled by the
     * constructor-initialized classes themselves.
     */
    @Before(order = 0)
    public void globalSetup(Scenario scenario) {
        // Log test execution start
        logger.debug("Preparing to execute scenario: {} with tags: {}",
                scenario.getName(), scenario.getSourceTagNames());

        // Any global setup logic can go here
        // For example: test data preparation, environment validation, etc.
    }

    /**
     * Global teardown hook that runs after all tests
     * This hook handles any cleanup that needs to happen after individual
     * test scenarios complete. The constructor-based approach means this
     * cleanup can focus on global concerns rather than individual test state.
     */
    @After(order = Integer.MAX_VALUE)
    public void globalTeardown(Scenario scenario) {
        // Log test execution completion
        logger.debug("Scenario execution completed: {} (Status: {}, Duration: {})",
                scenario.getName(), scenario.getStatus(), "N/A");

        // Any global cleanup logic can go here
        // For example: cleanup of global test data, environment reset, etc.
    }
}
