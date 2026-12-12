package com.idat.qa.base;

import com.idat.qa.config.ConfigReader;
import com.idat.qa.driver.BrowserType;
import com.idat.qa.driver.DriverManager;
import com.idat.qa.listeners.TestListener;
import com.idat.qa.pages.HomePage;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

/**
 * Clase base de todas las pruebas: cada clase de prueba es DUENA de su propio
 * navegador (lo abre en @BeforeClass y lo cierra en @AfterClass). Antes de cada
 * @Test se marca como navegador activo del hilo, para el reporte.
 * <p>
 * Navegador a usar (prioridad):
 * <ol>
 *     <li>Parametro "browser" del XML de la suite (suite cross-browser)</li>
 *     <li>Propiedad -Dbrowser=chrome|edge</li>
 *     <li>Valor "browser" de config.properties</li>
 * </ol>
 */
@Listeners(TestListener.class)
public abstract class BaseTest {

    protected WebDriver driver;
    protected BrowserType browser;

    @Parameters("browser")
    @BeforeClass(alwaysRun = true)
    public void startBrowser(@Optional("") String browserFromSuite) {
        String name = browserFromSuite.isBlank() ? ConfigReader.get("browser") : browserFromSuite;
        browser = BrowserType.from(name);
        driver = DriverManager.create(browser);
        DriverManager.bind(driver, browser);
    }

    /** Asegura que el reporte use el navegador de ESTA clase antes de cada prueba. */
    @BeforeMethod(alwaysRun = true)
    public void bindBrowser() {
        DriverManager.bind(driver, browser);
    }

    @AfterClass(alwaysRun = true)
    public void closeBrowser() {
        DriverManager.quit(driver, browser);
        driver = null;
    }

    /** Limpia cookies (sesion y carrito anonimo) y vuelve al inicio. */
    protected HomePage freshSession() {
        driver.manage().deleteAllCookies();
        return new HomePage(driver).open();
    }
}
