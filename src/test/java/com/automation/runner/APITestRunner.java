package com.automation.runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.automation.api.ApiConstants;
import org.automation.utils.ConfigReader;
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
                tags = "@API and @WorkflowTest",
                monochrome = true,
                publish = true
                )

public class APITestRunner extends AbstractTestNGCucumberTests {

    /**
     * Enables parallel execution at the scenario level
     * This method override is crucial for achieving the parallel execution
     * capabilities that were requested in the original requirements
     */
    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }

    @BeforeSuite
    public void executeBeforeSuite() {
        System.out.println("Before Suite: Setting up test environment");

      String env=ConfigReader.getProperty("execution.environment");
        System.out.println("Execution Environment: "+env);
        // now based on env set the URL and base path
        ApiConstants.BASE_URI=ConfigReader.getProperty(env+".api.base.url");
        System.out.println("Base URI: "+ApiConstants.BASE_URI);
        ApiConstants.BASE_PATH=ConfigReader.getProperty(env+".api.base.path");
        System.out.println("Base Path: "+ApiConstants.BASE_PATH);
    }
}