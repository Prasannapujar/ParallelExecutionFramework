package org.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    // Locators
    private final By usernameField = By.id("userName");
    private final By passwordField = By.id("password");
    private final By loginButton = By.id("login");
    private final By newUserButton = By.id("newUser");
    private final By logoutButton = By.id("submit");
    private final By userNameValue = By.id("userName-value");
    private final By loginErrorMessage = By.id("name");
    private final By bookStoreLink = By.xpath("//span[text()='Book Store']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToLoginPage() {
        navigateTo("https://demoqa.com/login");
    }

    public void enterUsername(String username) {
        sendKeys(usernameField, username);
    }

    public void enterPassword(String password) {
        sendKeys(passwordField, password);
    }

    public void clickLoginButton() {
        scrollToElement(loginButton);
        click(loginButton);
    }

    public void clickNewUserButton() {
        click(newUserButton);
    }

    public void clickLogoutButton() {
        if (isElementDisplayed(logoutButton)) {
            click(logoutButton);
        }
    }

    public void clickBookStoreLink() {
        click(bookStoreLink);
    }

    public void performLogin(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLoginButton();
        logger.info("Performed login with username: {}", username);
    }

    public boolean isLoginSuccessful() {
        return isElementDisplayed(userNameValue);
    }

    public boolean isLoginErrorDisplayed() {
        return isElementDisplayed(loginErrorMessage);
    }

    public String getLoggedInUsername() {
        if (isElementDisplayed(userNameValue)) {
            return getText(userNameValue);
        }
        return "";
    }

    public boolean isLogoutButtonDisplayed() {
        return isElementDisplayed(logoutButton);
    }
}