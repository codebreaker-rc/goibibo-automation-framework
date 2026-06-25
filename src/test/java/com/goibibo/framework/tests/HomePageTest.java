package com.goibibo.framework.tests;

import com.goibibo.framework.base.BaseTest;
import com.goibibo.framework.pages.HomePage;
import com.goibibo.framework.utils.ConfigReader;
import com.goibibo.framework.utils.JsonUtils;
import com.fasterxml.jackson.databind.JsonNode;

import io.qameta.allure.*;

import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Goibibo Regression")
@Feature("Homepage")
public class HomePageTest extends BaseTest {

    @Test(description = "Validate homepage loads with expected title and logo", retryAnalyzer = com.goibibo.framework.listeners.RetryAnalyzer.class)
    @Story("Homepage Load")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that Goibibo homepage loads, title contains keyword and logo is visible")
    public void validateHomePageLoad() {
        JsonNode data = JsonUtils.readJsonFile(ConfigReader.getProperty("jsonTestData", "testdata/testdata.json"));
        HomePage homePage = new HomePage(getDriver());
        homePage.handleCommonPopups();
        Assert.assertTrue(homePage.isHomePageLoaded(), "Homepage did not load correctly");
        Assert.assertTrue(homePage.getHomePageTitle().toLowerCase().contains(JsonUtils.getString(data, "/homepage/expectedTitleKeyword", "Goibibo").toLowerCase()),
                "Homepage title does not contain expected keyword");
    }

    @Test(description = "Verify homepage navigation tabs are present", retryAnalyzer = com.goibibo.framework.listeners.RetryAnalyzer.class)
    @Story("Homepage Navigation")
    @Severity(SeverityLevel.MINOR)
    public void validateHomePageNavigationTabs() {
        HomePage homePage = new HomePage(getDriver());
        homePage.handleCommonPopups();
        homePage.navigateToFlights();
        Assert.assertTrue(getDriver().getCurrentUrl().contains("flights") || getDriver().getTitle().contains("Flights"),
                "Flights tab navigation failed");
    }
}
