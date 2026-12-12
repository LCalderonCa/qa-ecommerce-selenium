package com.idat.qa.reports;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.markuputils.ExtentColor;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import com.idat.qa.driver.DriverManager;
import com.idat.qa.utils.ScreenshotUtils;
import org.testng.ITestResult;

import java.nio.file.Path;

/**
 * Traduce los eventos de TestNG al reporte ExtentReports.
 */
public final class ReportBridge {

    private ReportBridge() {
    }

    public static void start(ITestResult result) {
        String browser = DriverManager.getBrowserName();
        String title = buildTitle(result) + "  [" + browser + "]";

        ExtentTest test = ExtentManager.getInstance()
                .createTest(title, result.getTestClass().getRealClass().getSimpleName()
                        + "." + result.getMethod().getMethodName());
        test.assignDevice(browser);
        test.assignCategory(result.getMethod().getGroups());
        ReportLogger.setCurrentTest(test);
    }

    public static void success(ITestResult result) {
        ExtentTest test = ReportLogger.getCurrentTest();
        if (test == null) {
            return;
        }
        attachScreenshot(test, "Estado final de la prueba");
        test.pass(MarkupHelper.createLabel("PRUEBA EXITOSA", ExtentColor.GREEN));
        ReportLogger.clear();
    }

    public static void failure(ITestResult result) {
        ExtentTest test = ReportLogger.getCurrentTest();
        if (test == null) {
            return;
        }
        if (DriverManager.hasDriver()) {
            test.info("URL al momento del fallo: " + DriverManager.getDriver().getCurrentUrl());
            Path file = ScreenshotUtils.saveToFile(DriverManager.getDriver(),
                    "FALLO_" + result.getMethod().getMethodName() + "_" + DriverManager.getBrowserName());
            if (file != null) {
                test.info("Captura guardada en: " + file.toAbsolutePath());
            }
        }
        attachScreenshot(test, "Captura al momento del fallo");
        test.fail(result.getThrowable());
        test.fail(MarkupHelper.createLabel("PRUEBA FALLIDA", ExtentColor.RED));
        ReportLogger.clear();
    }

    public static void skipped(ITestResult result) {
        ExtentTest test = ReportLogger.getCurrentTest();
        if (test == null) {
            return;
        }
        if (result.wasRetried()) {
            // Intento fallido que sera reintentado: se elimina para no duplicar en el reporte
            ExtentManager.getInstance().removeTest(test);
        } else {
            String reason = result.getThrowable() != null ? result.getThrowable().getMessage() : "dependencia no cumplida";
            test.skip(MarkupHelper.createLabel("PRUEBA OMITIDA: " + reason, ExtentColor.GREY));
        }
        ReportLogger.clear();
    }

    private static void attachScreenshot(ExtentTest test, String title) {
        if (!DriverManager.hasDriver()) {
            return;
        }
        String base64 = ScreenshotUtils.asBase64(DriverManager.getDriver());
        if (base64 != null) {
            test.info(title, MediaEntityBuilder.createScreenCaptureFromBase64String(base64, title).build());
        }
    }

    private static String buildTitle(ITestResult result) {
        String description = result.getMethod().getDescription();
        String title = (description == null || description.isBlank())
                ? result.getMethod().getMethodName()
                : description;
        Object[] params = result.getParameters();
        if (params != null && params.length > 0 && params[0] instanceof String caso) {
            title += " - " + caso; // en DataProviders el primer parametro es el nombre del caso
        }
        return title;
    }
}
