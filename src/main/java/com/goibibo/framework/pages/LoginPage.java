package com.goibibo.framework.pages;

import com.goibibo.framework.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class LoginPage extends BasePage {

    @FindBy(xpath = "//span[contains(text(),'Login') or contains(text(),'Sign in')]/parent::*[contains(@class,'login') or contains(@class,'nav')] | //span[contains(@class,'login')]")
    private WebElement loginMenu;

    @FindBy(xpath = "//input[@type='tel' or @type='number' or contains(@placeholder,'Mobile') or contains(@placeholder,'Phone') or contains(@data-testid,'mobile')]")
    private WebElement mobileInput;

    @FindBy(xpath = "//button[contains(text(),'Get OTP') or contains(text(),'Continue') or contains(text(),'Verify') or contains(@data-testid,'otp')]")
    private WebElement getOtpButton;

    @FindBy(xpath = "//div[contains(@class,'error')] | //span[contains(@class,'error')] | //p[contains(@class,'error')] | //div[contains(text(),'valid') or contains(text(),'Invalid') or contains(text(),'required')]")
    private WebElement errorMessage;

    private final By loginPopup = By.xpath("//div[contains(@class,'login')] | //div[contains(@class,'auth')] | //div[contains(@class,'modal')]");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage openLogin() {
        waitUtils.waitForElementToBeClickable(loginMenu).click();
        log.info("Opened login popup");
        return this;
    }

    public LoginPage enterMobileNumber(String mobileNumber) {
        waitUtils.waitForVisibility(mobileInput).clear();
        mobileInput.sendKeys(mobileNumber);
        log.info("Entered mobile number: {}", mobileNumber);
        return this;
    }

    public LoginPage clickGetOtp() {
        safeClick(getOtpButton, "Get OTP button");
        return this;
    }

    public boolean isLoginPopupDisplayed() {
        return waitUtils.isElementPresentQuick(loginPopup, 5);
    }

    public boolean isErrorMessageDisplayed() {
        return isDisplayed(errorMessage) || waitUtils.isElementPresentQuick(By.xpath("//div[contains(@class,'error')]"), 3);
    }

    public String getErrorMessageText() {
        if (isDisplayed(errorMessage)) {
            return errorMessage.getText();
        }
        return "";
    }
}
