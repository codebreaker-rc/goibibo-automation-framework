package com.goibibo.framework.utils;

import io.qameta.allure.Allure;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ScreenshotUtils {

    private static final Logger log = LogManager.getLogger(ScreenshotUtils.class);
    private static final String SCREENSHOT_DIR = ConfigReader.getProperty("screenshotPath", "reports/screenshots");

    public static String captureScreenshot(WebDriver driver, String screenshotName) {
        if (driver == null) {
            log.warn("WebDriver is null, cannot capture screenshot");
            return null;
        }
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = screenshotName + "_" + timestamp + ".png";
            Path path = Paths.get(SCREENSHOT_DIR, fileName);
            Files.createDirectories(path.getParent());
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            FileUtils.copyFile(src, path.toFile());
            log.info("Screenshot saved at {}", path.toAbsolutePath());

            try (InputStream is = Files.newInputStream(path)) {
                Allure.addAttachment(screenshotName, "image/png", is, ".png");
            }
            return path.toString();
        } catch (Exception e) {
            log.error("Failed to capture screenshot", e);
            return null;
        }
    }

    public static byte[] getScreenshotBytes(WebDriver driver) {
        if (driver == null) {
            return new byte[0];
        }
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        } catch (Exception e) {
            log.error("Failed to capture screenshot bytes", e);
            return new byte[0];
        }
    }
}
