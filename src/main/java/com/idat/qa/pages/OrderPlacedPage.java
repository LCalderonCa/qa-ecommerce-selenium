package com.idat.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Confirmacion del pedido: https://automationexercise.com/payment_done/...
 */
public class OrderPlacedPage extends BasePage {

    private static final By TITLE = By.cssSelector("h2[data-qa='order-placed']");
    private static final By CONFIRMATION_MESSAGE = By.xpath("//h2[@data-qa='order-placed']/following-sibling::p");
    private static final By DOWNLOAD_INVOICE = By.xpath("//a[contains(normalize-space(),'Download Invoice')]");
    private static final By CONTINUE_BUTTON = By.cssSelector("a[data-qa='continue-button']");

    public OrderPlacedPage(WebDriver driver) {
        super(driver);
    }

    public OrderPlacedPage waitUntilLoaded() {
        waitUrlContains("/payment_done");
        waitVisible(TITLE);
        return this;
    }

    /** Texto mostrado: "ORDER PLACED!" */
    public String getTitle() {
        return getText(TITLE);
    }

    /** "Congratulations! Your order has been confirmed!" */
    public String getConfirmationMessage() {
        return getText(CONFIRMATION_MESSAGE);
    }

    public boolean isInvoiceAvailable() {
        return isVisible(DOWNLOAD_INVOICE, 5);
    }

    public HomePage clickContinue() {
        click(CONTINUE_BUTTON);
        handleAdRedirect();
        return new HomePage(driver).waitUntilLoaded();
    }
}
