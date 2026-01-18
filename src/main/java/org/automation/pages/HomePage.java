package org.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

    // Locators
    private final By elementsCard = By.xpath("//h5[text()='Elements']");
    private final By formsCard = By.xpath("//h5[text()='Forms']");
    private final By alertsCard = By.xpath("//h5[text()='Alerts, Frame & Windows']");
    private final By widgetsCard = By.xpath("//h5[text()='Widgets']");
    private final By interactionsCard = By.xpath("//h5[text()='Interactions']");
    private final By bookStoreCard = By.xpath("//h5[text()='Book Store Application']");
    private final By headerLogo = By.xpath("//img[@src='/images/Toolsqa.jpg']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void navigateToHomePage() {
        navigateTo("https://demoqa.com/");
    }

    public boolean isHomePageDisplayed() {
        return isElementDisplayed(headerLogo);
    }

    public void clickElementsCard() {
        scrollToElement(elementsCard);
        click(elementsCard);
        logger.info("Clicked on Elements card");
    }

    public void clickFormsCard() {
        scrollToElement(formsCard);
        click(formsCard);
        logger.info("Clicked on Forms card");
    }

    public void clickAlertsCard() {
        scrollToElement(alertsCard);
        click(alertsCard);
        logger.info("Clicked on Alerts, Frame & Windows card");
    }

    public void clickWidgetsCard() {
        scrollToElement(widgetsCard);
        click(widgetsCard);
        logger.info("Clicked on Widgets card");
    }

    public void clickInteractionsCard() {
        scrollToElement(interactionsCard);
        click(interactionsCard);
        logger.info("Clicked on Interactions card");
    }

    public void clickBookStoreCard() {
        scrollToElement(bookStoreCard);
        click(bookStoreCard);
        logger.info("Clicked on Book Store Application card");
    }

    public String getPageTitle() {
        return super.getPageTitle();
    }
}