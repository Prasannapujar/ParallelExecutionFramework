package org.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.ArrayList;

public class SearchPage extends BasePage {

    // Locators
    private final By searchBox = By.id("searchBox");
    private final By searchResults = By.xpath("//div[@class='rt-tr-group']//div[@class='rt-td']//a");
    private final By noRowsMessage = By.xpath("//div[text()='No rows found']");
    private final By loadingSpinner = By.xpath("//div[@class='loading']");
    private final By bookStoreHeader = By.xpath("//div[text()='Book Store']");
    private final By totalResults = By.xpath("//span[@class='select-wrap -pageSizeOptions']/following-sibling::span");

    public SearchPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToBookStore() {
        navigateTo("https://demoqa.com/books");
    }

    public void performSearch(String searchTerm) {
        if (isElementDisplayed(searchBox)) {
            sendKeys(searchBox, searchTerm);
            // Wait for search results to load
            waitForSearchResults();
            logger.info("Performed search for: {}", searchTerm);
        }
    }

    public void clearSearch() {
        if (isElementDisplayed(searchBox)) {
            findElement(searchBox).clear();
            waitForSearchResults();
            logger.info("Cleared search box");
        }
    }

    private void waitForSearchResults() {
        try {
            Thread.sleep(1000); // Wait for search to process
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public List<String> getSearchResults() {
        List<String> results = new ArrayList<>();
        try {
            List<WebElement> resultElements = findElements(searchResults);
            for (WebElement element : resultElements) {
                String bookTitle = element.getText();
                if (!bookTitle.isEmpty()) {
                    results.add(bookTitle);
                }
            }
        } catch (Exception e) {
            logger.debug("No search results found");
        }
        return results;
    }

    public boolean hasSearchResults() {
        boolean noRowsMessagePresent = isElementDisplayed(noRowsMessage);
        int resultsCount = getSearchResultsCount();

        logger.info("No rows message displayed: {}", noRowsMessagePresent);
        logger.info("Number of search results found: {}", resultsCount);

        boolean hasResults = (!noRowsMessagePresent) && (resultsCount > 0);
        logger.info("Search results status: {}", hasResults ? "Results found" : "No results available");

        return hasResults;
    }

    public boolean isNoResultsMessageDisplayed() {
        return isElementDisplayed(noRowsMessage);
    }

    public int getSearchResultsCount() {
        return getSearchResults().size();
    }

    public boolean isBookInSearchResults(String bookTitle) {
        List<String> results = getSearchResults();
        return results.stream().anyMatch(title -> title.contains(bookTitle));
    }

    public void clickOnSearchResult(String bookTitle) {
        By bookLocator = By.xpath("//a[contains(text(),'" + bookTitle + "')]");
        if (isElementDisplayed(bookLocator)) {
            click(bookLocator);
            logger.info("Clicked on search result: {}", bookTitle);
        } else {
            logger.warn("Book not found in search results: {}", bookTitle);
        }
    }

    public boolean isSearchBoxDisplayed() {
        return isElementDisplayed(searchBox);
    }

    public String getSearchBoxValue() {
        if (isElementDisplayed(searchBox)) {
            return findElement(searchBox).getAttribute("value");
        }
        return "";
    }

    public boolean isBookStoreHeaderDisplayed() {
        return isElementDisplayed(bookStoreHeader);
    }

    public boolean verifyPartialSearch(String searchTerm) {
        List<String> results = getSearchResults();
        if (results.isEmpty()) {
            return false;
        }

        return results.stream().allMatch(title ->
                title.toLowerCase().contains(searchTerm.toLowerCase()));
    }
}