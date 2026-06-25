package com.goibibo.framework.tests;

import com.goibibo.framework.base.BaseTest;
import com.goibibo.framework.pages.HomePage;

import io.qameta.allure.*;

import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Goibibo Regression")
@Feature("Popup & Overlay Handling")
public class PopupOverlayTest extends BaseTest {

    @Test(description = "Handle common popups and overlays on homepage", retryAnalyzer = com.goibibo.framework.listeners.RetryAnalyzer.class)
    @Story("Popup Handling")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that homepage can handle common popups and overlays without blocking the main workflow")
    public void handleHomePagePopups() {
        HomePage homePage = new HomePage(getDriver());
        homePage.handleCommonPopups();
        Assert.assertTrue(homePage.isHomePageLoaded(), "Homepage did not load after popup handling");
    }
}
