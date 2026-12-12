package com.idat.qa.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Captura de pantalla como evidencia.
 */
public final class ScreenshotUtils {

    private static final Logger LOG = LoggerFactory.getLogger(ScreenshotUtils.class);
    private static final Path SCREENSHOT_DIR = Paths.get("target", "screenshots");
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtils() {
    }

    /** Captura en Base64 (se incrusta en el reporte HTML). */
    public static String asBase64(WebDriver driver) {
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        } catch (RuntimeException e) {
            LOG.warn("No se pudo tomar la captura: {}", e.getMessage());
            return null;
        }
    }

    /** Guarda la captura en target/screenshots y devuelve la ruta. */
    public static Path saveToFile(WebDriver driver, String name) {
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Files.createDirectories(SCREENSHOT_DIR);
            String safeName = name.replaceAll("[^a-zA-Z0-9_-]", "_");
            Path file = SCREENSHOT_DIR.resolve(safeName + "_" + LocalDateTime.now().format(STAMP) + ".png");
            Files.write(file, png);
            return file;
        } catch (IOException | RuntimeException e) {
            LOG.warn("No se pudo guardar la captura: {}", e.getMessage());
            return null;
        }
    }
}
