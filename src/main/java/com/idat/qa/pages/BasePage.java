package com.idat.qa.pages;

import com.idat.qa.config.ConfigReader;
import com.idat.qa.pages.components.HeaderComponent;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;

/**
 * Clase base de todas las paginas (Page Object Model).
 * <p>
 * Centraliza las ESPERAS DINAMICAS (WebDriverWait + ExpectedConditions) y las
 * acciones comunes, de modo que ninguna pagina ni prueba use Thread.sleep().
 */
public abstract class BasePage {

    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    private static final String REMOVE_ADS_SCRIPT = """
            document.querySelectorAll(
              "ins.adsbygoogle, iframe[id^='aswift'], iframe[id^='google_ads'], iframe[src*='googlesyndication'],"
              + " #ad_position_box, div[id^='google_ads'], .google-auto-placed"
            ).forEach(function (e) { e.remove(); });
            """;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("timeout.explicit")));
    }

    /** Cabecera (menu) comun a todas las paginas. */
    public HeaderComponent header() {
        return new HeaderComponent(driver);
    }

    // ------------------------------------------------------------------ esperas

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected List<WebElement> waitAllVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    protected void waitInvisible(By locator) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    protected void waitUrlContains(String fragment) {
        wait.until(ExpectedConditions.urlContains(fragment));
    }

    /** Indica si el elemento se muestra antes del tiempo indicado, sin lanzar excepcion. */
    protected boolean isVisible(By locator, int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    // ------------------------------------------------------------------ acciones

    protected void click(By locator) {
        removeAds();
        WebElement element = waitClickable(locator);
        scrollIntoView(element);
        try {
            element.click();
        } catch (ElementClickInterceptedException | StaleElementReferenceException e) {
            log.warn("Click interceptado en {} ({}). Se reintenta con JavaScript.", locator, e.getClass().getSimpleName());
            removeAds();
            jsClick(waitClickable(locator));
        }
    }

    protected void type(By locator, String text) {
        WebElement element = waitVisible(locator);
        scrollIntoView(element);
        element.clear();
        if (text != null && !text.isEmpty()) {
            element.sendKeys(text);
        }
    }

    protected String getText(By locator) {
        return waitVisible(locator).getText().trim();
    }

    protected void selectByValue(By locator, String value) {
        new Select(waitVisible(locator)).selectByValue(value);
    }

    protected void selectByVisibleText(By locator, String text) {
        new Select(waitVisible(locator)).selectByVisibleText(text);
    }

    protected void check(By locator) {
        WebElement element = waitVisible(locator);
        if (!element.isSelected()) {
            click(locator);
        }
    }

    /** Mensaje de validacion HTML5 del navegador (ej. "Completa este campo"). */
    protected String getValidationMessage(By locator) {
        WebElement element = waitVisible(locator);
        Object message = js().executeScript("return arguments[0].validationMessage;", element);
        return message == null ? "" : message.toString().trim();
    }

    // ------------------------------------------------------------------ utilidades

    protected void navigateTo(String path) {
        driver.get(ConfigReader.baseUrl() + path);
        handleAdRedirect();
        removeAds();
    }

    protected JavascriptExecutor js() {
        return (JavascriptExecutor) driver;
    }

    protected void scrollIntoView(WebElement element) {
        js().executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", element);
    }

    protected void jsClick(WebElement element) {
        js().executeScript("arguments[0].click();", element);
    }

    /** Elimina del DOM los bloques de publicidad que pueden tapar elementos. */
    protected void removeAds() {
        try {
            js().executeScript(REMOVE_ADS_SCRIPT);
        } catch (RuntimeException ignored) {
            // la pagina puede estar navegando; no es critico
        }
    }

    /** Si la publicidad redirige a "#google_vignette", se recarga la URL limpia. */
    protected void handleAdRedirect() {
        String url = driver.getCurrentUrl();
        if (url != null && url.contains("#google_vignette")) {
            log.warn("Se detecto publicidad a pantalla completa (#google_vignette). Se recarga la pagina.");
            driver.get(url.replace("#google_vignette", ""));
        }
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
