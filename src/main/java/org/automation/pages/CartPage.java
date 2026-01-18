package org.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class CartPage extends BasePage {

    // Locators
    private final By profileHeading = By.xpath("//div[@class='main-header' and text()='Profile']");
    private final By deleteButton = By.id("delete-record-undefined");
    private final By deleteAllBooksButton = By.xpath("//button[text()='Delete All Books']");
    private final By okButton = By.id("closeSmallModal-ok");
    private final By cancelButton = By.id("closeSmallModal-cancel");
    private final By searchBox = By.id("searchBox");
    private final By userBooksTable = By.xpath("//div[@class='rt-table']");
    private final By noRowsFoundMessage = By.xpath("//div[text()='No rows found']");
    private final By bookTitleInProfile = By.xpath("//div[@class='rt-td']/a");
    private final By deleteBookIcon = By.xpath("//span[@title='Delete']");
    private final By goToBookStoreButton = By.id("gotoStore");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToProfile() {
        navigateTo("https://demoqa.com/profile");
    }

    public boolean isProfilePageDisplayed() {
        return isElementDisplayed(profileHeading);
    }

    public void searchInProfile(String bookName) {
        if (isElementDisplayed(searchBox)) {
            sendKeys(searchBox, bookName);
            logger.info("Searched for book in profile: {}", bookName);
        }
    }

    public void clearProfileSearch() {
        if (isElementDisplayed(searchBox)) {
            findElement(searchBox).clear();
            logger.info("Cleared profile search");
        }
    }

    public void clickDeleteAllBooks() {
        if (isElementDisplayed(deleteAllBooksButton)) {
            scrollToElement(deleteAllBooksButton);
            click(deleteAllBooksButton);
            logger.info("Clicked Delete All Books button");
        }
    }

    public void clickOkInModal() {
        if (isElementDisplayed(okButton)) {
            click(okButton);
            logger.info("Clicked OK in modal");
        }
    }

    public void clickCancelInModal() {
        if (isElementDisplayed(cancelButton)) {
            click(cancelButton);
            logger.info("Clicked Cancel in modal");
        }
    }

    public void clickGoToBookStore() {
        if (isElementDisplayed(goToBookStoreButton)) {
            click(goToBookStoreButton);
            logger.info("Clicked Go To Book Store button");
        }
    }

    public void deleteSpecificBook(String bookTitle) {
        By specificDeleteButton = By.xpath("//a[text()='" + bookTitle + "']/../..//span[@title='Delete']");
        if (isElementDisplayed(specificDeleteButton)) {
            click(specificDeleteButton);
            logger.info("Clicked delete button for book: {}", bookTitle);
        }
    }

    public boolean isBookInProfile(String bookTitle) {
        By bookLocator = By.xpath("//a[text()='" + bookTitle + "']");
        return isElementDisplayed(bookLocator);
    }

    public boolean isNoRowsFoundMessageDisplayed() {
        return isElementDisplayed(noRowsFoundMessage);
    }

    public int getBooksCountInProfile() {
        try {
            List<WebElement> books = findElements(bookTitleInProfile);
            return books.size();
        } catch (Exception e) {
            return 0;
        }
    }

    public boolean isDeleteAllBooksButtonDisplayed() {
        return isElementDisplayed(deleteAllBooksButton);
    }

    public boolean isUserBooksTableDisplayed() {
        return isElementDisplayed(userBooksTable);
    }
}