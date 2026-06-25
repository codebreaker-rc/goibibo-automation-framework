package com.goibibo.framework.listeners;

import com.goibibo.framework.base.DriverFactory;
import com.goibibo.framework.utils.ScreenshotUtils;

import io.qameta.allure.Allure;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class TestListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    @Override
    public void onStart(ITestContext context) {
        log.info("Test suite '{}' started", context.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("Test suite '{}' finished. Passed: {}, Failed: {}, Skipped: {}",
                context.getName(),
                context.getPassedTests().size(),
                context.getFailedTests().size(),
                context.getSkippedTests().size());
    }

    @Override
    public void onTestStart(ITestResult result) {
        log.info("Test started: {}", result.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("Test passed: {}", result.getName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        log.error("Test failed: {}", result.getName(), result.getThrowable());
        try {
            byte[] screenshot = ScreenshotUtils.getScreenshotBytes(DriverFactory.getDriver());
            if (screenshot != null && screenshot.length > 0) {
                Allure.addAttachment(result.getName() + "_failure", "image/png", new java.io.ByteArrayInputStream(screenshot), ".png");
            }
        } catch (Exception e) {
            log.warn("Could not attach screenshot to Allure", e);
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("Test skipped: {}", result.getName());
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        log.warn("Test failed within success percentage: {}", result.getName());
    }
}
