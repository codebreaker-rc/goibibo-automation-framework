package com.goibibo.framework.tests;

import com.goibibo.framework.base.BaseTest;
import com.goibibo.framework.pages.FlightResultsPage;
import com.goibibo.framework.pages.FlightSearchPage;
import com.goibibo.framework.pages.HomePage;
import com.goibibo.framework.utils.ConfigReader;
import com.goibibo.framework.utils.ExcelUtils;
import com.goibibo.framework.utils.JsonUtils;
import com.fasterxml.jackson.databind.JsonNode;

import io.qameta.allure.*;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Epic("Goibibo Regression")
@Feature("Flight Filters")
public class FlightFilterTest extends BaseTest {

    @Test(description = "Validate airline filter by IndiGo if available", retryAnalyzer = com.goibibo.framework.listeners.RetryAnalyzer.class)
    @Story("Airline Filter")
    @Severity(SeverityLevel.NORMAL)
    @Description("Apply IndiGo airline filter on search results and validate results are filtered")
    public void validateAirlineFilterIndiGo() {
        JsonNode data = JsonUtils.readJsonFile(ConfigReader.getProperty("jsonTestData", "testdata/testdata.json"));
        JsonNode oneWay = data.get("oneWayFlight");
        String airline = oneWay.get("airline").asText();

        List<Map<String, String>> excelData = ExcelUtils.readExcelSheet(
                ConfigReader.getProperty("excelTestData", "testdata/testdata.xlsx"), "FlightData");
        String expectedAirline = excelData.stream()
                .filter(row -> row.getOrDefault("Scenario", "").equalsIgnoreCase("OneWay"))
                .findFirst()
                .map(row -> row.getOrDefault("Airline", airline))
                .orElse(airline);

        HomePage homePage = new HomePage(getDriver());
        homePage.handleCommonPopups().navigateToFlights();

        FlightSearchPage searchPage = new FlightSearchPage(getDriver());
        LocalDate departureDate = LocalDate.now().plusDays(oneWay.get("daysFromToday").asInt());
        FlightResultsPage resultsPage = searchPage.selectOneWay()
                .enterFromCity(oneWay.get("source").asText())
                .enterToCity(oneWay.get("destination").asText())
                .selectDepartureDate(departureDate)
                .clickSearch();

        Assert.assertTrue(resultsPage.isResultsPageLoaded(), "Results page did not load");
        resultsPage.applyAirlineFilter(expectedAirline);
        Assert.assertTrue(resultsPage.areResultsFilteredByAirline(expectedAirline),
                "No results found after applying airline filter: " + expectedAirline);
    }
}
