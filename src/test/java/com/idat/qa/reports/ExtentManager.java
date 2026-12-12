package com.idat.qa.reports;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.idat.qa.config.ConfigReader;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Configura el reporte HTML (ExtentReports) que se genera en target/reports.
 */
public final class ExtentManager {

    private static ExtentReports extent;
    private static Path reportPath;

    private ExtentManager() {
    }

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            reportPath = Paths.get("target", "reports", "Reporte_Automatizacion_" + stamp + ".html");

            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath.toString());
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setEncoding("UTF-8");
            spark.config().setDocumentTitle("QA E-commerce - Reporte de pruebas");
            spark.config().setReportName("Automatizacion del flujo de ventas - automationexercise.com");
            spark.config().setTimeStampFormat("dd/MM/yyyy HH:mm:ss");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Aplicacion", ConfigReader.baseUrl());
            extent.setSystemInfo("Sistema operativo", System.getProperty("os.name") + " " + System.getProperty("os.version"));
            extent.setSystemInfo("Java", System.getProperty("java.version"));
            extent.setSystemInfo("Framework", "Selenium WebDriver + TestNG (Page Object Model)");
            extent.setSystemInfo("Equipo", "QA - IDAT Calidad de Software");
        }
        return extent;
    }

    public static synchronized void flush() {
        if (extent != null) {
            extent.flush();
            System.out.println("\n>>> Reporte HTML generado en: " + reportPath.toAbsolutePath() + "\n");
        }
    }
}
