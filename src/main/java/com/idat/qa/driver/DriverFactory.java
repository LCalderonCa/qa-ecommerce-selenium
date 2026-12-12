package com.idat.qa.driver;

import com.idat.qa.config.ConfigReader;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chromium.ChromiumDriver;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Crea instancias de WebDriver para Chrome, Edge y Firefox.
 * <p>
 * Los drivers (chromedriver / msedgedriver / geckodriver) los resuelve automaticamente
 * <b>Selenium Manager</b> (incluido en Selenium 4.6+): detecta la version instalada
 * del navegador y descarga el driver compatible, por lo que no hace falta
 * descargar ni configurar rutas manualmente.
 */
public final class DriverFactory {

    private static final Logger LOG = LoggerFactory.getLogger(DriverFactory.class);

    // Selenium avisa "Unable to find CDP implementation matching NNN" cuando el navegador es mas
    // nuevo que los modulos DevTools incluidos. No afecta: solo usamos executeCdpCommand.
    // Se guardan referencias para que la configuracion del logger no se pierda.
    private static final java.util.logging.Logger DEVTOOLS_LOG = quiet("org.openqa.selenium.devtools");
    private static final java.util.logging.Logger CHROMIUM_LOG = quiet("org.openqa.selenium.chromium");

    private static java.util.logging.Logger quiet(String name) {
        java.util.logging.Logger logger = java.util.logging.Logger.getLogger(name);
        logger.setLevel(java.util.logging.Level.SEVERE);
        return logger;
    }

    private DriverFactory() {
    }

    public static WebDriver create(BrowserType browser) {
        LOG.info("Iniciando navegador: {} (headless={})", browser.displayName(), isHeadless());

        WebDriver driver = switch (browser) {
            case CHROME -> new ChromeDriver(configure(new ChromeOptions()));
            case EDGE -> new EdgeDriver(configure(new EdgeOptions()));
            case FIREFOX -> new FirefoxDriver(configureFirefox(new FirefoxOptions()));
        };

        driver.manage().timeouts().implicitlyWait(Duration.ZERO); // solo esperas explicitas
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getInt("timeout.pageload")));
        if (!isHeadless()) {
            driver.manage().window().maximize();
        }

        if (ConfigReader.getBoolean("block.ads") && driver instanceof ChromiumDriver chromium) {
            blockAds(chromium);
        }
        return driver;
    }

    /**
     * Opciones comunes para Chrome y Edge (ambos basados en Chromium).
     */
    private static <T extends ChromiumOptions<?>> T configure(T options) {
        options.setPageLoadStrategy(PageLoadStrategy.fromString(ConfigReader.get("page.load.strategy", "eager")));
        options.addArguments(
                "--disable-notifications",
                "--disable-infobars",
                "--disable-search-engine-choice-screen",
                "--disable-features=AutofillServerCommunication",
                "--no-first-run",
                "--no-default-browser-check",
                "--remote-allow-origins=*",
                "--lang=es-PE"
        );
        if (isHeadless()) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        }
        // En contenedores Linux / CI
        if (System.getProperty("os.name", "").toLowerCase().contains("linux")) {
            options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
        }

        // Evita el popup del gestor de contrasenas ("Cambiar contrasena", "Guardar contrasena")
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        // Evita el popup "Guardar direccion / tarjeta" del autocompletado
        prefs.put("autofill.profile_enabled", false);
        prefs.put("autofill.address_enabled", false);
        prefs.put("autofill.credit_card_enabled", false);
        options.setExperimentalOption("prefs", prefs);
        options.setExperimentalOption("excludeSwitches", List.of("enable-automation"));
        return options;
    }

    /**
     * Opciones de Firefox. Firefox no usa CDP, asi que la publicidad se bloquea
     * resolviendo esos dominios a localhost (preferencia network.dns.localDomains).
     */
    private static FirefoxOptions configureFirefox(FirefoxOptions options) {
        options.setPageLoadStrategy(PageLoadStrategy.fromString(ConfigReader.get("page.load.strategy", "eager")));
        if (isHeadless()) {
            options.addArguments("-headless", "--width=1920", "--height=1080");
        }
        options.addPreference("dom.webnotifications.enabled", false);
        options.addPreference("signon.rememberSignons", false);
        options.addPreference("extensions.formautofill.addresses.enabled", false);
        options.addPreference("extensions.formautofill.creditCards.enabled", false);
        options.addPreference("intl.accept_languages", "es-PE, es");
        if (ConfigReader.getBoolean("block.ads")) {
            options.addPreference("network.dns.localDomains", ConfigReader.get("ads.blocked.hosts", ""));
        }
        return options;
    }

    /**
     * El sitio de pruebas muestra publicidad (Google Ads) que puede tapar botones
     * o redirigir a "#google_vignette". Se bloquean esos dominios con el protocolo
     * CDP (Chrome DevTools Protocol), disponible en Chrome y Edge.
     */
    private static void blockAds(ChromiumDriver driver) {
        List<String> blocked = Arrays.stream(ConfigReader.get("ads.blocked.urls", "").split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        try {
            driver.executeCdpCommand("Network.enable", new HashMap<>());
            Map<String, Object> params = new HashMap<>();
            params.put("urls", blocked);
            driver.executeCdpCommand("Network.setBlockedURLs", params);
            LOG.info("Bloqueo de publicidad activado ({} patrones)", blocked.size());
        } catch (RuntimeException e) {
            LOG.warn("No se pudo activar el bloqueo de publicidad via CDP: {}", e.getMessage());
        }
    }

    private static boolean isHeadless() {
        return ConfigReader.getBoolean("headless");
    }
}
