package com.goibibo.framework.pages;

import com.goibibo.framework.base.BasePage;
import com.goibibo.framework.utils.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

public class HomePage extends BasePage {

    @FindBy(css = "[data-testid='goibibo-logo'], .goibibo-logo, header a[href='/']")
    private WebElement logo;

    @FindBy(xpath = "//span[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'flight')] | " +
            "//a[contains(translate(@href,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'flight')] | " +
            "//div[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'flight')]")
    private WebElement flightsTab;

    @FindBy(css = "#root, body")
    private WebElement rootContainer;

    private final By closePopup = By.xpath("//span[contains(@class,'close')] | //button[contains(@class,'close')] | //div[contains(@class,'modal')]//span | //*[contains(@data-testid,'close')] | //div[@class='logSprite icClose'] | //*[contains(@class,'icClose')]");
    private final By genericOverlay = By.cssSelector("div[class*='modal'], div[class*='overlay'], div[class*='popup'], div[class*='dialog']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public boolean isHomePageLoaded() {
        String url = getPageUrl().toLowerCase();
        String title = getPageTitle().toLowerCase();
        boolean isGoibibo = url.contains("goibibo") || title.contains("goibibo") || title.contains("flights") || title.contains("hotels");
        boolean logoDisplayed = isDisplayed(logo) || isDisplayed(rootContainer);
        log.info("Homepage loaded check: url={}, title={}, logo={}", url, title, logoDisplayed);
        return isGoibibo && logoDisplayed;
    }

    public String getHomePageTitle() {
        return getPageTitle();
    }

    public HomePage navigateToFlights() {
        handleCommonPopups();
        try {
            safeClick(flightsTab, "Flights tab");
        } catch (Exception e) {
            log.warn("Flights tab not found, navigating directly to configured flights URL");
            driver.get(ConfigReader.getProperty("flightsUrl", "https://www.goibibo.com/flights/"));
        }
        return this;
    }

    public HomePage handleCommonPopups() {
        List<WebElement> popups = driver.findElements(genericOverlay);
        for (WebElement popup : popups) {
            try {
                if (popup.isDisplayed()) {
                    List<WebElement> closeButtons = popup.findElements(closePopup);
                    if (!closeButtons.isEmpty()) {
                        closeButtons.get(0).click();
                        log.info("Closed a popup/overlay");
                    } else {
                        driver.findElements(closePopup).stream()
                                .filter(WebElement::isDisplayed)
                                .findFirst()
                                .ifPresent(WebElement::click);
                    }
                }
            } catch (Exception e) {
                log.debug("Popup handling skipped: {}", e.getMessage());
            }
        }
        return this;
    }
}
