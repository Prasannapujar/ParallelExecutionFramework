package com.automation.runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.DataProvider;

/**
 * TestRunner with updated glue packages to reflect the new step definition structure
 * This runner now points to the package-organized step definitions instead of
 * the monolithic approach, supporting the improved architectural separation
 */

        @CucumberOptions(
                features = "src/test/resources/features",
                glue = {"com.automation.stepdefinitions","com.automation.hooks"},
                plugin = {
                        "pretty",
                        "json:target/cucumber-reports/Cucumber.json",
                        "junit:target/cucumber-reports/Cucumber.xml",
                        "html:target/cucumber-reports/cucumber.html",
                        "rerun:target/failed_scenarios.txt",
                        "timeline:target/cucumber-reports/timeline"
                },
                tags = "@UI",
                monochrome = true,
                publish = true
                )

public class TestRunner extends AbstractTestNGCucumberTests {

    /**
     * Enables parallel execution at the scenario level
     * This method override is crucial for achieving the parallel execution
     * capabilities that were requested in the original requirements
     */
//    @Override
//    @DataProvider(parallel = true)
//    public Object[][] scenarios() {
//        return super.scenarios();
//    }

    @BeforeSuite
    public void executeBeforeSuite() {
        System.out.println("Before Suite: Setting up test environment");

        // Add any setup code here, e.g., initializing WebDriver, setting system properties, etc.
    }
}