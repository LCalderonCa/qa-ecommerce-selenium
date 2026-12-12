package com.idat.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Listado de productos: https://automationexercise.com/products
 */
public class ProductsPage extends BasePage {

    private static final By TITLE = By.xpath("//h2[contains(@class,'title') and contains(normalize-space(),'All Products')]");
    private static final By PRODUCT_CARDS = By.cssSelector(".features_items .productinfo");

    // Modal que aparece tras agregar un producto
    private static final By CART_MODAL = By.cssSelector("#cartModal .modal-content");
    private static final By CART_MODAL_MESSAGE = By.cssSelector("#cartModal .modal-body p");
    private static final By CONTINUE_SHOPPING = By.cssSelector("#cartModal button.close-modal");
    private static final By VIEW_CART = By.cssSelector("#cartModal a[href='/view_cart']");

    public ProductsPage(WebDriver driver) {
        super(driver);
    }

    public ProductsPage open() {
        navigateTo("/products");
        return waitUntilLoaded();
    }

    public ProductsPage waitUntilLoaded() {
        waitVisible(TITLE);
        waitAllVisible(PRODUCT_CARDS);
        return this;
    }

    // ---- Localizadores dinamicos por id de producto
    private static By productCard(int productId) {
        return By.xpath("//div[contains(@class,'productinfo')][a[@data-product-id='" + productId + "']]");
    }

    private static By addToCartButton(int productId) {
        return By.cssSelector(".productinfo a.add-to-cart[data-product-id='" + productId + "']");
    }

    public String getProductName(int productId) {
        return waitVisible(productCard(productId)).findElement(By.tagName("p")).getText().trim();
    }

    public String getProductPrice(int productId) {
        return waitVisible(productCard(productId)).findElement(By.tagName("h2")).getText().trim();
    }

    private void addToCart(int productId) {
        click(addToCartButton(productId));
        waitVisible(CART_MODAL);
        log.info("Producto {} agregado. Mensaje: {}", productId, getText(CART_MODAL_MESSAGE));
    }

    /** Agrega el producto y sigue comprando (cierra el modal). */
    public ProductsPage addToCartAndContinue(int productId) {
        addToCart(productId);
        click(CONTINUE_SHOPPING);
        waitInvisible(CART_MODAL);
        return this;
    }

    /** Agrega el producto y va directamente al carrito. */
    public CartPage addToCartAndViewCart(int productId) {
        addToCart(productId);
        click(VIEW_CART);
        return new CartPage(driver).waitUntilLoaded();
    }
}
