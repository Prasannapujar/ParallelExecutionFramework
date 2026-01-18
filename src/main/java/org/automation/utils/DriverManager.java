package org.automation.utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;

import java.net.MalformedURLException;
import java.net.URL;

public class DriverManager {

    private static final Logger logger = org.slf4j.LoggerFactory.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    public static void  setDriver(String browser, String executionEnvironment) {

        WebDriver driver=null;

        if(executionEnvironment.equalsIgnoreCase("local")) {
            driver=CreateLocalDriver(browser);
            logger.info("Initialized local WebDriver for browser: " + browser);
        } else if(executionEnvironment.equalsIgnoreCase("remote")) {
            driver=CreateRemoteDriver(browser);
            logger.info("Initialized remote WebDriver for browser: " + browser);
        } else {
            throw new IllegalArgumentException("Invalid execution environment: " + executionEnvironment);
        }

        if(driver!=null)
        {
            driver.manage().window().maximize();
            logger.info("Browser window maximized");
            driverThreadLocal.set(driver);
            logger.info("WebDriver instance set in ThreadLocal");

        }


    }

    private static WebDriver CreateLocalDriver(String browser) {
        // Implement logic to create local WebDriver instance based on browser type
        // Example: if(browser.equalsIgnoreCase("chrome")) { return new ChromeDriver(); }
         if(browser.equalsIgnoreCase("chrome")) {
             WebDriverManager.chromedriver().setup();
             ChromeOptions options = new ChromeOptions();
                options.addArguments("--remote-allow-origins=*");
                options.addArguments("--no-sandbox");
                options.addArguments("--disable-dev-shm-usage");
                options.addArguments("--disable-gpu");
                return new ChromeDriver(options);

         } else if(browser.equalsIgnoreCase("firefox")) {
             WebDriverManager.firefoxdriver().setup();
             FirefoxOptions options = new FirefoxOptions();
             options.addArguments("--no-sandbox");
             options.addArguments("--disable-dev-shm-usage");
             return new FirefoxDriver(options);

         } else {
             throw new IllegalArgumentException("Unsupported browser for local execution: " + browser);
         }
    }

    private static WebDriver CreateRemoteDriver(String browser) {
        // Implement logic to create remote WebDriver instance based on browser type
        // Example: if(browser.equalsIgnoreCase("chrome")) { return new RemoteWebDriver(new URL("http://remote-server:4444/wd/hub"), new ChromeOptions()); }

        String remoteUrl = System.getProperty("remote.url", "http://localhost:4444/wd/hub");
        if(browser.equalsIgnoreCase("chrome")) {
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--remote-allow-origins=*");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--disable-gpu");
            try {
                return new RemoteWebDriver(new URL(remoteUrl), options);
            } catch (MalformedURLException e) {
                throw new RuntimeException("Invalid remote URL: " + remoteUrl, e);
            }
        } else if(browser.equalsIgnoreCase("firefox")) {
            FirefoxOptions options = new FirefoxOptions();
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            try {
                return new RemoteWebDriver(new URL(remoteUrl), options);
            } catch (MalformedURLException e) {
                throw new RuntimeException("Invalid remote URL: " + remoteUrl, e);
            }
        } else {
            throw new IllegalArgumentException("Unsupported browser for remote execution: " + browser);
        }

    }

    public static WebDriver getDriver() {
        return driverThreadLocal.get();
    }

    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            driver.quit();
            driverThreadLocal.remove();
            logger.info("WebDriver instance quit and removed from ThreadLocal");
        }
    }
}