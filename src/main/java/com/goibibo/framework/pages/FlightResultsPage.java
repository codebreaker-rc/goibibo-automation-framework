package com.goibibo.framework.pages;

import com.goibibo.framework.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

public class FlightResultsPage extends BasePage {

    @FindBy(xpath = "//div[contains(@class,'flight')] | //div[contains(@data-testid,'flight')] | //div[contains(@class,'srp')] | //div[contains(@class,'results')]")
    private WebElement resultsContainer;

    @FindBy(xpath = "//div[contains(@class,'loader')] | //div[contains(@class,'spinner')]")
    private WebElement loader;

    private final By airlineCheckbox(String airline) {
        return By.xpath("//span[contains(text(),'" + airline + "')]/ancestor::label[contains(@class,'checkbox')] | " +
                "//input[@type='checkbox']/following-sibling::span[contains(text(),'" + airline + "')]/parent::label | " +
                "//div[contains(text(),'" + airline + "')]/ancestor::label");
    }

    private final By flightCards = By.xpath("//div[contains(@class,'flightCard')] | //div[contains(@class,'srpCard')] | //div[contains(@data-testid,'flightCard')] | //div[contains(@class,'listing')]");

    public FlightResultsPage(WebDriver driver) {
        super(driver);
    }

    public boolean isResultsPageLoaded() {
        waitUtils.waitForInvisibility(loader);
        return waitUtils.isElementPresentQuick(flightCards, 25);
    }

    public int getFlightCardCount() {
        try {
            waitUtils.waitForInvisibility(loader);
            List<WebElement> cards = driver.findElements(flightCards);
            log.info("Found {} flight cards", cards.size());
            return cards.size();
        } catch (Exception e) {
            log.warn("Could not count flight cards", e);
            return 0;
        }
    }

    public FlightResultsPage applyAirlineFilter(String airline) {
        By filter = airlineCheckbox(airline);
        if (waitUtils.isElementPresentQuick(filter, 5)) {
            safeClick(driver.findElement(filter), airline + " filter");
            waitUtils.waitForInvisibility(loader);
            log.info("Applied airline filter: {}", airline);
        } else {
            log.warn("Airline filter not available: {}", airline);
        }
        return this;
    }

    public boolean areResultsFilteredByAirline(String airline) {
        List<WebElement> cards = driver.findElements(flightCards);
        if (cards.isEmpty()) return false;
        int matching = 0;
        for (WebElement card : cards) {
            if (card.getText().toLowerCase().contains(airline.toLowerCase())) {
                matching++;
            }
        }
        log.info("{} out of {} cards match airline {}", matching, cards.size(), airline);
        return matching > 0;
    }
}
