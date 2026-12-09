package com.cleartrip.listeners;

import com.cleartrip.driver.DriverFactory;
import com.cleartrip.utils.ScreenshotUtils;
import org.testng.ITestListener;
import org.testng.ITestResult;

/** Captures a screenshot on failure; runs before @AfterMethod quits the browser. */
public class TestListener implements ITestListener {
    @Override
    public void onTestFailure(ITestResult result) {
        if (DriverFactory.get() != null) {
            ScreenshotUtils.capture(DriverFactory.get(), result.getMethod().getMethodName());
        }
    }
}
