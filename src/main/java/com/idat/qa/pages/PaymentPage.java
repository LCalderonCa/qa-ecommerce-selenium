package com.idat.qa.pages;

import com.idat.qa.model.PaymentCard;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Pago: https://automationexercise.com/payment
 */
public class PaymentPage extends BasePage {

    private static final By TITLE = By.xpath("//h2[contains(normalize-space(),'Payment')]");
    private static final By NAME_ON_CARD = By.cssSelector("input[data-qa='name-on-card']");
    private static final By CARD_NUMBER = By.cssSelector("input[data-qa='card-number']");
    private static final By CVC = By.cssSelector("input[data-qa='cvc']");
    private static final By EXPIRY_MONTH = By.cssSelector("input[data-qa='expiry-month']");
    private static final By EXPIRY_YEAR = By.cssSelector("input[data-qa='expiry-year']");
    private static final By PAY_BUTTON = By.cssSelector("button[data-qa='pay-button']");

    public PaymentPage(WebDriver driver) {
        super(driver);
    }

    public PaymentPage waitUntilLoaded() {
        waitUrlContains("/payment");
        waitVisible(TITLE);
        waitVisible(NAME_ON_CARD);
        return this;
    }

    private void fillCard(PaymentCard card) {
        type(NAME_ON_CARD, card.nameOnCard());
        type(CARD_NUMBER, card.cardNumber());
        type(CVC, card.cvc());
        type(EXPIRY_MONTH, card.expiryMonth());
        type(EXPIRY_YEAR, card.expiryYear());
    }

    /** Pago con datos validos: se espera la confirmacion del pedido. */
    public OrderPlacedPage payAndConfirm(PaymentCard card) {
        fillCard(card);
        click(PAY_BUTTON);
        handleAdRedirect();
        return new OrderPlacedPage(driver).waitUntilLoaded();
    }

    /** Intento de pago que se espera que FALLE (permanece en esta pagina). */
    public PaymentPage attemptPay(PaymentCard card) {
        fillCard(card);
        click(PAY_BUTTON);
        return this;
    }

    public boolean isStillOnPaymentPage() {
        return getCurrentUrl().contains("/payment") && !getCurrentUrl().contains("/payment_done");
    }

    public String getNameOnCardValidationMessage() {
        return getValidationMessage(NAME_ON_CARD);
    }

    public String getCardNumberValidationMessage() {
        return getValidationMessage(CARD_NUMBER);
    }
}
