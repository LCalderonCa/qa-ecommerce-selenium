package com.idat.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Revision del pedido: https://automationexercise.com/checkout
 */
public class CheckoutPage extends BasePage {

    private static final By ADDRESS_DETAILS_TITLE = By.xpath("//h2[contains(normalize-space(),'Address Details')]");
    private static final By DELIVERY_ADDRESS = By.id("address_delivery");
    private static final By BILLING_ADDRESS = By.id("address_invoice");
    private static final By PRODUCT_NAMES = By.cssSelector("#cart_info .cart_description h4 a");
    private static final By TOTAL_AMOUNT = By.xpath("//td[.//b[normalize-space()='Total Amount']]/following-sibling::td//p");
    private static final By COMMENT = By.cssSelector("textarea[name='message']");
    private static final By PLACE_ORDER = By.cssSelector("a[href='/payment']");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public CheckoutPage waitUntilLoaded() {
        waitUrlContains("/checkout");
        waitVisible(ADDRESS_DETAILS_TITLE);
        return this;
    }

    public String getDeliveryAddress() {
        return getText(DELIVERY_ADDRESS);
    }

    public String getBillingAddress() {
        return getText(BILLING_ADDRESS);
    }

    public List<String> getProductNames() {
        return waitAllVisible(PRODUCT_NAMES).stream().map(WebElement::getText).map(String::trim).toList();
    }

    public String getTotalAmount() {
        return getText(TOTAL_AMOUNT);
    }

    public CheckoutPage addComment(String comment) {
        type(COMMENT, comment);
        return this;
    }

    public PaymentPage placeOrder() {
        click(PLACE_ORDER);
        handleAdRedirect();
        return new PaymentPage(driver).waitUntilLoaded();
    }
}
