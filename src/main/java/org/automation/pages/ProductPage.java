package org.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class ProductPage extends BasePage {

    // Locators
    private final By booksList = By.xpath("//div[@class='rt-tr-group']");
    private final By bookTitle = By.xpath("//span[@class='mr-2']/a");
    private final By searchBox = By.id("searchBox");
    private final By profileLink = By.xpath("//span[text()='Profile']");
    private final By bookStoreLink = By.xpath("//span[text()='Book Store']");
    private final By addToCollectionButton = By.xpath("//button[text()='Add To Your Collection']");
    private final By backToBookStoreButton = By.xpath("//button[text()='Back To Book Store']");
    private final By noRowsMessage = By.xpath("//div[text()='No rows found']");
    private final By bookImage = By.xpath("//img[@class='mx-auto d-block']");

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToBookStore() {
        navigateTo("https://demoqa.com/books");
    }

    public void searchForBook(String bookName) {
        sendKeys(searchBox, bookName);
        logger.info("Searched for book: {}", bookName);
    }

    public void clearSearch() {
        findElement(searchBox).clear();
        logger.info("Cleared search box");
    }

    public void clickOnBook(String bookTitle) {
        By bookLocator = By.xpath("//a[text()='" + bookTitle + "']");
        if (isElementDisplayed(bookLocator)) {
            click(bookLocator);
            logger.info("Clicked on book: {}", bookTitle);
        } else {
            logger.warn("Book not found: {}", bookTitle);
        }
    }

    public void clickProfileLink() {
        click(profileLink);
    }

    public void clickBookStoreLink() {
        click(bookStoreLink);
    }

    public void clickAddToCollection() {
        if (isElementDisplayed(addToCollectionButton)) {
            scrollToElement(addToCollectionButton);
            click(addToCollectionButton);
            logger.info("Clicked Add To Collection button");
        }
    }

    public void clickBackToBookStore() {
        if (isElementDisplayed(backToBookStoreButton)) {
            click(backToBookStoreButton);
        }
    }

    public boolean isBookDisplayed(String bookTitle) {
        By bookLocator = By.xpath("//a[text()='" + bookTitle + "']");
        return isElementDisplayed(bookLocator);
    }

    public boolean isNoResultsMessageDisplayed() {
        return isElementDisplayed(noRowsMessage);
    }

    public int getBooksCount() {
        try {
            List<WebElement> books = findElements(bookTitle);
            return books.size();
        } catch (Exception e) {
            return 0;
        }
    }

    public boolean isBookImageDisplayed() {
        return isElementDisplayed(bookImage);
    }

    public boolean isAddToCollectionButtonDisplayed() {
        return isElementDisplayed(addToCollectionButton);
    }
}