package com.idat.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Carrito de compras: https://automationexercise.com/view_cart
 */
public class CartPage extends BasePage {

    private static final By BREADCRUMB_ACTIVE = By.cssSelector(".breadcrumb li.active");
    private static final By CART_ROWS = By.cssSelector("#cart_info_table tbody tr[id^='product-']");
    private static final By PRODUCT_NAMES = By.cssSelector("#cart_info_table .cart_description h4 a");
    private static final By PROCEED_TO_CHECKOUT = By.xpath("//a[contains(@class,'check_out')]");
    private static final By EMPTY_CART = By.id("empty_cart");

    // Modal que aparece al hacer checkout sin iniciar sesion
    private static final By CHECKOUT_MODAL = By.cssSelector("#checkoutModal .modal-content");
    private static final By CHECKOUT_MODAL_MESSAGE = By.xpath("//div[@id='checkoutModal']//div[contains(@class,'modal-body')]/p[1]");
    private static final By CHECKOUT_MODAL_LOGIN_LINK = By.cssSelector("#checkoutModal a[href='/login']");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public CartPage open() {
        navigateTo("/view_cart");
        return waitUntilLoaded();
    }

    public CartPage waitUntilLoaded() {
        waitUrlContains("/view_cart");
        waitVisible(BREADCRUMB_ACTIVE);
        return this;
    }

    public int getItemCount() {
        return driver.findElements(CART_ROWS).size();
    }

    public List<String> getProductNames() {
        return waitAllVisible(PRODUCT_NAMES).stream().map(WebElement::getText).map(String::trim).toList();
    }

    public String getQuantity(int productId) {
        return getText(By.cssSelector("#product-" + productId + " .cart_quantity button"));
    }

    public String getUnitPrice(int productId) {
        return getText(By.cssSelector("#product-" + productId + " .cart_price p"));
    }

    public String getLineTotal(int productId) {
        return getText(By.cssSelector("#product-" + productId + " .cart_total_price"));
    }

    public boolean isEmpty() {
        return isVisible(EMPTY_CART, 3);
    }

    /** Checkout con sesion iniciada: lleva a la pagina de checkout. */
    public CheckoutPage proceedToCheckout() {
        click(PROCEED_TO_CHECKOUT);
        handleAdRedirect();
        return new CheckoutPage(driver).waitUntilLoaded();
    }

    /** Checkout SIN sesion: se espera que aparezca el modal que exige registrarse / iniciar sesion. */
    public CartPage attemptCheckoutWithoutLogin() {
        click(PROCEED_TO_CHECKOUT);
        return this;
    }

    public boolean isCheckoutModalDisplayed() {
        return isVisible(CHECKOUT_MODAL, 5);
    }

    public String getCheckoutModalMessage() {
        return getText(CHECKOUT_MODAL_MESSAGE);
    }

    public LoginPage goToLoginFromCheckoutModal() {
        click(CHECKOUT_MODAL_LOGIN_LINK);
        return new LoginPage(driver).waitUntilLoaded();
    }
}
