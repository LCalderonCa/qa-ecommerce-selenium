package com.idat.qa.listeners;

import com.idat.qa.config.ConfigReader;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Reintenta una prueba fallida N veces (propiedad retry.count).
 * Mitiga fallos intermitentes ajenos al sistema (red lenta, publicidad del sitio).
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private int attempts = 0;

    @Override
    public boolean retry(ITestResult result) {
        int max = Integer.parseInt(ConfigReader.get("retry.count", "0"));
        if (attempts < max) {
            attempts++;
            System.out.printf("Reintentando %s (intento %d de %d)%n",
                    result.getMethod().getMethodName(), attempts, max);
            return true;
        }
        return false;
    }
}
