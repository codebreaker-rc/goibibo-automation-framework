package com.goibibo.framework.base;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

import com.goibibo.framework.utils.WaitUtils;

public abstract class BasePage {

    protected final Logger log = LogManager.getLogger(this.getClass());
    protected WebDriver driver;
    protected WaitUtils waitUtils;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
        PageFactory.initElements(driver, this);
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getPageUrl() {
        return driver.getCurrentUrl();
    }

    protected void safeClick(WebElement element, String name) {
        waitUtils.waitForElementToBeClickable(element).click();
        log.info("Clicked on {}", name);
    }

    protected void safeSendKeys(WebElement element, String text, String name) {
        waitUtils.waitForVisibility(element).clear();
        element.sendKeys(text);
        log.info("Entered '{}' into {}", text, name);
    }

    protected String safeGetText(WebElement element, String name) {
        String text = waitUtils.waitForVisibility(element).getText();
        log.info("Text of {}: {}", name, text);
        return text;
    }

    protected boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
