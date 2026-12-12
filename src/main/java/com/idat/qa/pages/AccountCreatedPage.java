package com.idat.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Confirmacion de cuenta creada: https://automationexercise.com/account_created
 */
public class AccountCreatedPage extends BasePage {

    private static final By TITLE = By.cssSelector("h2[data-qa='account-created']");
    private static final By CONTINUE_BUTTON = By.cssSelector("a[data-qa='continue-button']");

    public AccountCreatedPage(WebDriver driver) {
        super(driver);
    }

    public AccountCreatedPage waitUntilLoaded() {
        waitVisible(TITLE);
        return this;
    }

    /** Texto mostrado: "ACCOUNT CREATED!" */
    public String getTitle() {
        return getText(TITLE);
    }

    public HomePage clickContinue() {
        click(CONTINUE_BUTTON);
        handleAdRedirect();
        return new HomePage(driver).waitUntilLoaded();
    }
}
