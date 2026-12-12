package com.idat.qa.listeners;

import com.idat.qa.reports.ExtentManager;
import com.idat.qa.reports.ReportBridge;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Listener de TestNG: crea una entrada en el reporte por cada prueba, adjunta
 * capturas (siempre al finalizar y con mayor detalle si falla) y genera el HTML.
 */
public class TestListener implements ITestListener, ISuiteListener {

    @Override
    public void onStart(ISuite suite) {
        ExtentManager.getInstance();
    }

    @Override
    public void onFinish(ISuite suite) {
        ExtentManager.flush();
    }

    @Override
    public void onTestStart(ITestResult result) {
        ReportBridge.start(result);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ReportBridge.success(result);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ReportBridge.failure(result);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ReportBridge.skipped(result);
    }
}
