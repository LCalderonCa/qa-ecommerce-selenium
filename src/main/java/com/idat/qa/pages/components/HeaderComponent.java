package com.idat.qa.pages.components;

import com.idat.qa.pages.AccountDeletedPage;
import com.idat.qa.pages.BasePage;
import com.idat.qa.pages.CartPage;
import com.idat.qa.pages.LoginPage;
import com.idat.qa.pages.ProductsPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Menu superior del sitio (presente en todas las paginas).
 */
public class HeaderComponent extends BasePage {

    private static final By SIGNUP_LOGIN_LINK = By.cssSelector("#header a[href='/login']");
    private static final By PRODUCTS_LINK = By.cssSelector("#header a[href='/products']");
    private static final By CART_LINK = By.cssSelector("#header a[href='/view_cart']");
    private static final By LOGOUT_LINK = By.cssSelector("#header a[href='/logout']");
    private static final By DELETE_ACCOUNT_LINK = By.cssSelector("#header a[href='/delete_account']");
    private static final By LOGGED_IN_AS = By.xpath("//header//a[contains(normalize-space(.),'Logged in as')]/b");

    public HeaderComponent(WebDriver driver) {
        super(driver);
    }

    public LoginPage goToSignupLogin() {
        click(SIGNUP_LOGIN_LINK);
        return new LoginPage(driver).waitUntilLoaded();
    }

    public ProductsPage goToProducts() {
        click(PRODUCTS_LINK);
        handleAdRedirect();
        return new ProductsPage(driver).waitUntilLoaded();
    }

    public CartPage goToCart() {
        click(CART_LINK);
        return new CartPage(driver).waitUntilLoaded();
    }

    public LoginPage logout() {
        click(LOGOUT_LINK);
        return new LoginPage(driver).waitUntilLoaded();
    }

    public AccountDeletedPage deleteAccount() {
        click(DELETE_ACCOUNT_LINK);
        handleAdRedirect();
        return new AccountDeletedPage(driver);
    }

    public boolean isUserLoggedIn() {
        return isVisible(LOGGED_IN_AS, 3);
    }

    /** Nombre que muestra "Logged in as &lt;nombre&gt;". */
    public String getLoggedInUsername() {
        return getText(LOGGED_IN_AS);
    }
}
