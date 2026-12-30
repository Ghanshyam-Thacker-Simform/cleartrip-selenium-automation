package com.cleartrip.testFixtures;

import com.cleartrip.sharedUtilities.*;
import com.cleartrip.testHooks.*;
import org.openqa.selenium.*;
import org.testng.annotations.*;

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
