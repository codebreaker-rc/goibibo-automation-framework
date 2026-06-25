package com.goibibo.framework.pages;

import com.goibibo.framework.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class FlightSearchPage extends BasePage {

    @FindBy(xpath = "//span[contains(text(),'One Way')]")
    private WebElement oneWayRadio;

    @FindBy(xpath = "//span[contains(text(),'Round Trip')]")
    private WebElement roundTripRadio;

    @FindBy(xpath = "//p[contains(text(),'From') or contains(text(),'from')]/following::input[1]")
    private WebElement fromInput;

    @FindBy(xpath = "//p[contains(text(),'To') or contains(text(),'to')]/following::input[1]")
    private WebElement toInput;

    @FindBy(css = "[data-testid='departureDate']")
    private WebElement departureDateField;

    @FindBy(css = "[data-testid='returnDate']")
    private WebElement returnDateField;

    @FindBy(xpath = "//button[contains(text(),'Search') or contains(@data-testid,'search')]")
    private WebElement searchButton;

    private final By citySuggestion = By.xpath("//li[contains(@class,'Suggestion')] | //div[contains(@class,'Suggestion')] | //span[contains(@class,'city')]/parent::div");

    public FlightSearchPage(WebDriver driver) {
        super(driver);
    }

    public FlightSearchPage selectOneWay() {
        safeClick(oneWayRadio, "One Way");
        return this;
    }

    public FlightSearchPage selectRoundTrip() {
        safeClick(roundTripRadio, "Round Trip");
        return this;
    }

    public FlightSearchPage enterFromCity(String city) {
        safeClick(fromInput, "From field");
        fromInput.clear();
        fromInput.sendKeys(city);
        waitUtils.sleep(800);
        selectFirstMatchingCity(city);
        return this;
    }

    public FlightSearchPage enterToCity(String city) {
        safeClick(toInput, "To field");
        toInput.clear();
        toInput.sendKeys(city);
        waitUtils.sleep(800);
        selectFirstMatchingCity(city);
        return this;
    }

    private void selectFirstMatchingCity(String city) {
        List<WebElement> suggestions = waitUtils.waitForPresenceOfAllElements(citySuggestion);
        for (WebElement suggestion : suggestions) {
            if (suggestion.getText().toLowerCase().contains(city.toLowerCase())) {
                suggestion.click();
                return;
            }
        }
        if (!suggestions.isEmpty()) {
            suggestions.get(0).click();
        } else {
            new Actions(driver).sendKeys(Keys.ENTER).perform();
        }
    }

    public FlightSearchPage selectDepartureDate(LocalDate date) {
        String day = date.format(DateTimeFormatter.ofPattern("d"));
        String monthYear = date.format(DateTimeFormatter.ofPattern("MMMM yyyy"));
        By dateLocator = By.xpath(
                "//div[contains(@aria-label,'" + monthYear + "')]//div[text()='" + day + "'] | " +
                "//div[contains(@class,'DayPicker-Day')]//p[text()='" + day + "']/parent::div[contains(@aria-label,'" + monthYear + "')] | " +
                "//div[contains(@class,'calender')]//div[contains(@class,'DayPicker-Day') and contains(@aria-label,'" + monthYear + "')]//p[text()='" + day + "']");
        try {
            waitUtils.waitForElementToBeClickable(dateLocator).click();
        } catch (Exception e) {
            log.warn("Departure date selector failed for {}, trying generic day", date);
            By genericDay = By.xpath("//div[contains(@class,'DayPicker-Day') and not(contains(@class,'disabled'))]//p[text()='" + day + "']");
            waitUtils.waitForElementToBeClickable(genericDay).click();
        }
        return this;
    }

    public FlightSearchPage selectReturnDate(LocalDate date) {
        String day = date.format(DateTimeFormatter.ofPattern("d"));
        String monthYear = date.format(DateTimeFormatter.ofPattern("MMMM yyyy"));
        By dateLocator = By.xpath(
                "//div[contains(@aria-label,'" + monthYear + "')]//div[text()='" + day + "'] | " +
                "//div[contains(@class,'DayPicker-Day')]//p[text()='" + day + "']/parent::div[contains(@aria-label,'" + monthYear + "')]");
        try {
            waitUtils.waitForElementToBeClickable(dateLocator).click();
        } catch (Exception e) {
            log.warn("Return date selector failed for {}, trying generic day", date);
            By genericDay = By.xpath("//div[contains(@class,'DayPicker-Day') and not(contains(@class,'disabled'))]//p[text()='" + day + "']");
            waitUtils.waitForElementToBeClickable(genericDay).click();
        }
        return this;
    }

    public FlightResultsPage clickSearch() {
        safeClick(searchButton, "Search button");
        return new FlightResultsPage(driver);
    }
}
