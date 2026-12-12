package com.idat.qa.driver;

import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Indica que WebDriver esta "activo" en el hilo actual (ThreadLocal), para que el
 * listener del reporte tome capturas del navegador correcto cuando Chrome y Edge
 * se ejecutan en paralelo.
 * <p>
 * IMPORTANTE: este registro NO es dueno del navegador. Cada clase de prueba crea,
 * usa y cierra su propio WebDriver (ver BaseTest). Asi, abrir o cerrar el navegador
 * de una clase nunca afecta al de otra clase que se ejecute en el mismo hilo.
 */
public final class DriverManager {

    private static final Logger LOG = LoggerFactory.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static final ThreadLocal<BrowserType> BROWSER = new ThreadLocal<>();

    private DriverManager() {
    }

    /** Crea un navegador nuevo (no lo registra como activo). */
    public static WebDriver create(BrowserType browser) {
        return DriverFactory.create(browser);
    }

    /** Marca el driver como activo en el hilo actual. */
    public static void bind(WebDriver driver, BrowserType browser) {
        DRIVER.set(driver);
        BROWSER.set(browser);
    }

    /** Quita el registro solo si el driver activo es el indicado. */
    public static void unbind(WebDriver driver) {
        if (DRIVER.get() == driver) {
            DRIVER.remove();
            BROWSER.remove();
        }
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("No hay un WebDriver activo para el hilo actual");
        }
        return driver;
    }

    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    public static String getBrowserName() {
        BrowserType browser = BROWSER.get();
        return browser == null ? "N/A" : browser.displayName();
    }

    /** Cierra el navegador indicado y lo quita del registro si estaba activo. */
    public static void quit(WebDriver driver, BrowserType browser) {
        if (driver == null) {
            return;
        }
        try {
            driver.quit();
            LOG.info("Navegador {} cerrado", browser == null ? "N/A" : browser.displayName());
        } catch (RuntimeException e) {
            LOG.warn("Error al cerrar el navegador: {}", e.getMessage());
        } finally {
            unbind(driver);
        }
    }
}
