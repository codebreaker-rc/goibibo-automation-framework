package com.goibibo.framework.tests;

import com.goibibo.framework.base.BaseTest;
import com.goibibo.framework.pages.FlightResultsPage;
import com.goibibo.framework.pages.FlightSearchPage;
import com.goibibo.framework.pages.HomePage;
import com.goibibo.framework.utils.ConfigReader;
import com.goibibo.framework.utils.JsonUtils;
import com.fasterxml.jackson.databind.JsonNode;

import io.qameta.allure.*;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.LocalDate;

@Epic("Goibibo Regression")
@Feature("Flight Search")
public class FlightSearchTest extends BaseTest {

    @Test(description = "One-way flight search from Delhi to Mumbai with future date", retryAnalyzer = com.goibibo.framework.listeners.RetryAnalyzer.class)
    @Story("One-Way Flight Search")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Search one-way flights from Delhi to Mumbai for a future date")
    public void oneWayFlightSearchDelhiToMumbai() {
        JsonNode data = JsonUtils.readJsonFile(ConfigReader.getProperty("jsonTestData", "testdata/testdata.json"));
        JsonNode oneWay = data.get("oneWayFlight");

        HomePage homePage = new HomePage(getDriver());
        homePage.handleCommonPopups().navigateToFlights();

        FlightSearchPage searchPage = new FlightSearchPage(getDriver());
        LocalDate departureDate = LocalDate.now().plusDays(oneWay.get("daysFromToday").asInt());
        searchPage.selectOneWay()
                .enterFromCity(oneWay.get("source").asText())
                .enterToCity(oneWay.get("destination").asText())
                .selectDepartureDate(departureDate)
                .clickSearch();

        FlightResultsPage resultsPage = new FlightResultsPage(getDriver());
        Assert.assertTrue(resultsPage.isResultsPageLoaded(), "Flight results page did not load");
        Assert.assertTrue(resultsPage.getFlightCardCount() > 0, "No flight results found");
    }

    @Test(description = "Round-trip flight search from Bengaluru to Chennai with future dates", retryAnalyzer = com.goibibo.framework.listeners.RetryAnalyzer.class)
    @Story("Round-Trip Flight Search")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Search round-trip flights from Bengaluru to Chennai for future departure and return dates")
    public void roundTripFlightSearchBengaluruToChennai() {
        JsonNode data = JsonUtils.readJsonFile(ConfigReader.getProperty("jsonTestData", "testdata/testdata.json"));
        JsonNode roundTrip = data.get("roundTripFlight");

        HomePage homePage = new HomePage(getDriver());
        homePage.handleCommonPopups().navigateToFlights();

        FlightSearchPage searchPage = new FlightSearchPage(getDriver());
        LocalDate departureDate = LocalDate.now().plusDays(roundTrip.get("departureDaysFromToday").asInt());
        LocalDate returnDate = LocalDate.now().plusDays(roundTrip.get("returnDaysFromToday").asInt());
        searchPage.selectRoundTrip()
                .enterFromCity(roundTrip.get("source").asText())
                .enterToCity(roundTrip.get("destination").asText())
                .selectDepartureDate(departureDate)
                .selectReturnDate(returnDate)
                .clickSearch();

        FlightResultsPage resultsPage = new FlightResultsPage(getDriver());
        Assert.assertTrue(resultsPage.isResultsPageLoaded(), "Round-trip flight results page did not load");
        Assert.assertTrue(resultsPage.getFlightCardCount() > 0, "No round-trip flight results found");
    }
}
