package com.goibibo.framework.listeners;

import com.goibibo.framework.utils.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger log = LogManager.getLogger(RetryAnalyzer.class);
    private final int maxRetryCount = ConfigReader.getIntProperty("maxRetryCount", 2);
    private int retryCount = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < maxRetryCount && !result.isSuccess()) {
            retryCount++;
            log.warn("Retrying test '{}' (attempt {}/{})", result.getName(), retryCount, maxRetryCount);
            return true;
        }
        return false;
    }
}
