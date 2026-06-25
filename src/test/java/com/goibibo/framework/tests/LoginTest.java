package com.goibibo.framework.tests;

import com.goibibo.framework.base.BaseTest;
import com.goibibo.framework.pages.HomePage;
import com.goibibo.framework.pages.LoginPage;
import com.goibibo.framework.utils.ConfigReader;
import com.goibibo.framework.utils.JsonUtils;
import com.fasterxml.jackson.databind.JsonNode;

import io.qameta.allure.*;

import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Goibibo Regression")
@Feature("Login")
public class LoginTest extends BaseTest {

    @Test(description = "Invalid login with invalid mobile number should show error or OTP screen", retryAnalyzer = com.goibibo.framework.listeners.RetryAnalyzer.class)
    @Story("Invalid Login / OTP Negative Validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Enter invalid mobile number and request OTP without bypassing OTP. Validate error or OTP screen appears.")
    public void invalidLoginOtpNegativeValidation() {
        JsonNode data = JsonUtils.readJsonFile(ConfigReader.getProperty("jsonTestData", "testdata/testdata.json"));
        JsonNode loginData = data.get("invalidLogin");
        String mobileNumber = loginData.get("mobileNumber").asText();
        String expectedKeyword = loginData.get("expectedError").asText();

        HomePage homePage = new HomePage(getDriver());
        homePage.handleCommonPopups();

        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.openLogin()
                .enterMobileNumber(mobileNumber)
                .clickGetOtp();

        Assert.assertTrue(loginPage.isLoginPopupDisplayed(), "Login popup did not appear");
        Assert.assertTrue(loginPage.isErrorMessageDisplayed() || loginPage.getErrorMessageText().toLowerCase().contains(expectedKeyword),
                "Expected error or validation message not displayed for invalid mobile number");
    }
}
