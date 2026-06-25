package com.goibibo.framework.base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariDriver;

import com.goibibo.framework.utils.ConfigReader;

import java.net.URL;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class DriverFactory {

    private static final Logger log = LogManager.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> tlDriver = new ThreadLocal<>();

    public static WebDriver getDriver() {
        return tlDriver.get();
    }

    public static void setDriver(WebDriver driver) {
        tlDriver.set(driver);
    }

    public static void quitDriver() {
        WebDriver driver = tlDriver.get();
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception e) {
                log.warn("Error while quitting driver", e);
            } finally {
                tlDriver.remove();
            }
        }
    }

    public static void initializeDriver(String browser) {
        initializeDriver(browser, null);
    }

    public static void initializeDriver(String browser, String gridHubUrl) {
        WebDriver driver;
        boolean runHeadless = Boolean.parseBoolean(ConfigReader.getProperty("headless", "false"));
        boolean runIncognito = Boolean.parseBoolean(ConfigReader.getProperty("incognito", "false"));
        boolean useGrid = Boolean.parseBoolean(ConfigReader.getProperty("useGrid", "false"));

        if (gridHubUrl != null && !gridHubUrl.isBlank()) {
            driver = createRemoteDriver(browser, gridHubUrl);
        } else if (useGrid) {
            driver = createRemoteDriver(browser, null);
        } else {
            driver = createLocalDriver(browser, runHeadless, runIncognito);
        }

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(
                Long.parseLong(ConfigReader.getProperty("implicitWait", "10"))));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(
                Long.parseLong(ConfigReader.getProperty("pageLoadTimeout", "30"))));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(
                Long.parseLong(ConfigReader.getProperty("scriptTimeout", "30"))));

        if (Boolean.parseBoolean(ConfigReader.getProperty("maximizeBrowser", "true"))) {
            driver.manage().window().maximize();
        }

        setDriver(driver);
        log.info("Initialized {} driver on thread {}", browser, Thread.currentThread().getId());
    }

    private static WebDriver createLocalDriver(String browser, boolean headless, boolean incognito) {
        switch (browser.toLowerCase()) {
            case "chrome":
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                if (headless) chromeOptions.addArguments("--headless=new");
                if (incognito) chromeOptions.addArguments("--incognito");
                chromeOptions.addArguments("--disable-notifications");
                chromeOptions.addArguments("--disable-popup-blocking");
                chromeOptions.addArguments("--disable-gpu");
                chromeOptions.addArguments("--no-sandbox");
                chromeOptions.addArguments("--disable-dev-shm-usage");
                chromeOptions.addArguments("--window-size=1920,1080");
                chromeOptions.addArguments("--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
                chromeOptions.addArguments("--disable-blink-features=AutomationControlled");
                chromeOptions.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
                chromeOptions.setExperimentalOption("useAutomationExtension", false);
                return new ChromeDriver(chromeOptions);
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) firefoxOptions.addArguments("--headless");
                return new FirefoxDriver(firefoxOptions);
            case "edge":
                WebDriverManager.edgedriver().setup();
                EdgeOptions edgeOptions = new EdgeOptions();
                if (headless) edgeOptions.addArguments("--headless=new");
                return new EdgeDriver(edgeOptions);
            case "safari":
                return new SafariDriver();
            default:
                throw new IllegalArgumentException("Unsupported browser: " + browser);
        }
    }

    private static WebDriver createRemoteDriver(String browser, String gridHubUrl) {
        try {
            String hub = gridHubUrl != null ? gridHubUrl : ConfigReader.getProperty("gridHubUrl", "http://localhost:4444/wd/hub");
            DesiredCapabilities caps = new DesiredCapabilities();
            caps.setBrowserName(browser);
            Map<String, Object> selenoidOptions = new HashMap<>();
            selenoidOptions.put("enableVNC", true);
            selenoidOptions.put("enableVideo", true);
            caps.setCapability("selenoid:options", selenoidOptions);
            log.info("Connecting to Selenium Grid at {}", hub);
            return new RemoteWebDriver(new URL(hub), caps);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create remote driver", e);
        }
    }
}
