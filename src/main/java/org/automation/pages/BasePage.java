package org.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.JavascriptExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;

public class BasePage {
    protected final Logger logger = LoggerFactory.getLogger(this.getClass());
    protected WebDriver driver;
    protected WebDriverWait wait;
    protected Actions actions;
    protected JavascriptExecutor jsExecutor;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        this.actions = new Actions(driver);
        this.jsExecutor = (JavascriptExecutor) driver;
    }

    // Element interaction methods
    protected WebElement findElement(By locator) {
        logger.debug("Finding element: {}", locator);
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    protected List<WebElement> findElements(By locator) {
        logger.debug("Finding elements: {}", locator);
        return wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
    }

    protected WebElement waitForElementToBeClickable(By locator) {
        logger.debug("Waiting for element to be clickable: {}", locator);
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void click(By locator) {
        WebElement element = waitForElementToBeClickable(locator);
        element.click();
        logger.info("Clicked on element: {}", locator);
    }

    protected void sendKeys(By locator, String text) {
        WebElement element = findElement(locator);
        element.clear();
        element.sendKeys(text);
        logger.info("Entered text '{}' in element: {}", text, locator);
    }

    protected String getText(By locator) {
        WebElement element = findElement(locator);
        String text = element.getText();
        logger.debug("Retrieved text '{}' from element: {}", text, locator);
        return text;
    }

    protected boolean isElementDisplayed(By locator) {
        try {
            WebElement element = findElement(locator);
            boolean isDisplayed = element.isDisplayed();
            logger.debug("Element {} is displayed: {}", locator, isDisplayed);
            return isDisplayed;
        } catch (Exception e) {
            logger.debug("Element {} is not displayed", locator);
            return false;
        }
    }

    protected boolean isElementEnabled(By locator) {
        WebElement element = findElement(locator);
        boolean isEnabled = element.isEnabled();
        logger.debug("Element {} is enabled: {}", locator, isEnabled);
        return isEnabled;
    }

    protected void selectByVisibleText(By locator, String text) {
        WebElement element = findElement(locator);
        Select select = new Select(element);
        select.selectByVisibleText(text);
        logger.info("Selected option '{}' from dropdown: {}", text, locator);
    }

    protected void selectByValue(By locator, String value) {
        WebElement element = findElement(locator);
        Select select = new Select(element);
        select.selectByValue(value);
        logger.info("Selected option with value '{}' from dropdown: {}", value, locator);
    }

    protected void hoverOverElement(By locator) {
        WebElement element = findElement(locator);
        actions.moveToElement(element).perform();
        logger.info("Hovered over element: {}", locator);
    }

    protected void scrollToElement(By locator) {
        WebElement element = findElement(locator);
        jsExecutor.executeScript("arguments[0].scrollIntoView(true);", element);
        logger.info("Scrolled to element: {}", locator);
    }

    protected void waitForPageToLoad() {
        wait.until(webDriver -> jsExecutor.executeScript("return document.readyState").equals("complete"));
        logger.debug("Page loaded completely");
    }

    // Navigation methods
    protected void navigateTo(String url) {
        driver.get(url);
        waitForPageToLoad();
        logger.info("Navigated to: {}", url);
    }

    public String getCurrentUrl() {
        String url = driver.getCurrentUrl();
        logger.debug("Current URL: {}", url);
        return url;
    }

    protected String getPageTitle() {
        String title = driver.getTitle();
        logger.debug("Page title: {}", title);
        return title;
    }

    protected void refreshPage() {
        driver.navigate().refresh();
        waitForPageToLoad();
        logger.info("Page refreshed");
    }
}