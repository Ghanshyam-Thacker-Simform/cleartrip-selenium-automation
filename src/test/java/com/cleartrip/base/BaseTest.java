package com.cleartrip.base;

import com.cleartrip.driver.DriverFactory;
import org.openqa.selenium.WebDriver;
import com.cleartrip.listeners.TestListener;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.BeforeMethod;

@Listeners(TestListener.class)
public abstract class BaseTest {
    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DriverFactory.start();
        driver = DriverFactory.get();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quit();
    }
}
