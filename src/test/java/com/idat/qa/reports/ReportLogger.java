package com.idat.qa.reports;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.markuputils.ExtentColor;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import com.idat.qa.driver.DriverManager;
import com.idat.qa.utils.ScreenshotUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Registra pasos y evidencias tanto en la consola como en el reporte HTML.
 */
public final class ReportLogger {

    private static final Logger LOG = LoggerFactory.getLogger("TEST");
    private static final ThreadLocal<ExtentTest> CURRENT = new ThreadLocal<>();

    private ReportLogger() {
    }

    static void setCurrentTest(ExtentTest test) {
        CURRENT.set(test);
    }

    static ExtentTest getCurrentTest() {
        return CURRENT.get();
    }

    static void clear() {
        CURRENT.remove();
    }

    /** Paso de la prueba. */
    public static void step(String message) {
        LOG.info("[{}] PASO: {}", DriverManager.getBrowserName(), message);
        ExtentTest test = CURRENT.get();
        if (test != null) {
            test.info(message);
        }
    }

    /** Validacion exitosa. */
    public static void pass(String message) {
        LOG.info("[{}] OK: {}", DriverManager.getBrowserName(), message);
        ExtentTest test = CURRENT.get();
        if (test != null) {
            test.pass(message);
        }
    }

    /**
     * Mensaje de error mostrado por el SISTEMA (casos negativos). Se resalta en el reporte
     * y se adjunta captura como evidencia.
     */
    public static void systemMessage(String context, String message) {
        LOG.info("[{}] MENSAJE DEL SISTEMA ({}): \"{}\"", DriverManager.getBrowserName(), context, message);
        ExtentTest test = CURRENT.get();
        if (test != null) {
            test.info(MarkupHelper.createLabel("Mensaje del sistema - " + context + ": \"" + message + "\"",
                    ExtentColor.ORANGE));
        }
        screenshot("Evidencia: " + context);
    }

    /** Adjunta una captura de pantalla al reporte. */
    public static void screenshot(String title) {
        ExtentTest test = CURRENT.get();
        if (test == null || !DriverManager.hasDriver()) {
            return;
        }
        String base64 = ScreenshotUtils.asBase64(DriverManager.getDriver());
        if (base64 != null) {
            test.info(title, MediaEntityBuilder.createScreenCaptureFromBase64String(base64, title).build());
        }
    }
}
