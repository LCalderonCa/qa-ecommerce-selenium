package com.idat.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Confirmacion de cuenta eliminada: https://automationexercise.com/delete_account
 */
public class AccountDeletedPage extends BasePage {

    private static final By TITLE = By.cssSelector("h2[data-qa='account-deleted']");
    private static final By CONTINUE_BUTTON = By.cssSelector("a[data-qa='continue-button']");

    public AccountDeletedPage(WebDriver driver) {
        super(driver);
    }

    /** Texto mostrado: "ACCOUNT DELETED!" */
    public String getTitle() {
        return getText(TITLE);
    }

    public HomePage clickContinue() {
        click(CONTINUE_BUTTON);
        handleAdRedirect();
        return new HomePage(driver).waitUntilLoaded();
    }
}
