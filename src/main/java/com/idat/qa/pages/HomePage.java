package com.idat.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Pagina de inicio: https://automationexercise.com/
 */
public class HomePage extends BasePage {

    private static final By LOGO = By.cssSelector("img[alt='Website for automation practice']");
    private static final By SLIDER = By.id("slider");
    private static final By CONSENT_BUTTON = By.cssSelector("button.fc-cta-consent");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        navigateTo("/");
        acceptCookiesIfPresent();
        return waitUntilLoaded();
    }

    public HomePage waitUntilLoaded() {
        waitVisible(LOGO);
        return this;
    }

    public boolean isLoaded() {
        return isVisible(LOGO, 5) && isVisible(SLIDER, 5);
    }

    /** En algunas regiones aparece un aviso de consentimiento de cookies. */
    private void acceptCookiesIfPresent() {
        if (isVisible(CONSENT_BUTTON, 2)) {
            click(CONSENT_BUTTON);
            log.info("Aviso de cookies aceptado");
        }
    }
}
