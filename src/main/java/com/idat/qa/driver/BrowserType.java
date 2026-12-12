package com.idat.qa.driver;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Navegadores soportados por el framework.
 */
public enum BrowserType {
    CHROME("Google Chrome"),
    EDGE("Microsoft Edge"),
    FIREFOX("Mozilla Firefox");

    private final String displayName;

    BrowserType(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public static BrowserType from(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("No se indico el navegador");
        }
        String normalized = value.trim().toUpperCase();
        if (normalized.equals("MSEDGE") || normalized.equals("MICROSOFTEDGE")) {
            return EDGE;
        }
        if (normalized.equals("FF") || normalized.equals("MOZILLA")) {
            return FIREFOX;
        }
        try {
            return BrowserType.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            String supported = Arrays.stream(values()).map(Enum::name).collect(Collectors.joining(", "));
            throw new IllegalArgumentException(
                    "Navegador no soportado: '" + value + "'. Valores permitidos: " + supported, e);
        }
    }
}
