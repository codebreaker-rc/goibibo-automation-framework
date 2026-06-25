package com.goibibo.framework.base;

import com.goibibo.framework.utils.ConfigReader;
import com.goibibo.framework.utils.ScreenshotUtils;

import io.qameta.allure.Step;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Parameters;

import java.lang.reflect.Method;

public abstract class BaseTest {

    protected static final Logger log = LogManager.getLogger(BaseTest.class);

    @BeforeSuite
    public void beforeSuite() {
        ConfigReader.loadProperties();
    }

    @BeforeMethod
    @Parameters({"browser", "gridHubUrl"})
    @Step("Initialize driver and navigate to application URL")
    public void beforeMethod(Method method, String browser, String gridHubUrl) {
        if (browser == null) browser = ConfigReader.getProperty("browser", "chrome");
        DriverFactory.initializeDriver(browser, gridHubUrl);
        log.info("Starting test: {} on thread {}", method.getName(), Thread.currentThread().getId());
        String url = ConfigReader.getProperty("baseUrl", "https://goibibo.com");
        DriverFactory.getDriver().get(url);
    }

    @AfterMethod
    @Step("Capture screenshot on failure and quit driver")
    public void afterMethod(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            log.error("Test failed: {}", result.getName());
            ScreenshotUtils.captureScreenshot(DriverFactory.getDriver(), result.getName());
        }
        DriverFactory.quitDriver();
    }

    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }
}
