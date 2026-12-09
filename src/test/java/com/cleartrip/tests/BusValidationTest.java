package com.cleartrip.tests;

import com.cleartrip.base.BaseTest;
import com.cleartrip.pages.BusSearchPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Cleartrip web")
@Feature("Buses")
@Story("Validation rules (negative cases)")
public class BusValidationTest extends BaseTest {

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_CRIT_10: same or blank source/destination does not search")
    public void tcCrit10_sameOrBlankLocations() {
        BusSearchPage page = new BusSearchPage(driver).open();
        page.clickSearch();
        Assert.assertTrue(page.isOnSearchPage(), "blank fields must not search; URL: " + page.currentUrl());

        page.setFrom("Mumbai").setTo("Mumbai").clickSearch();
        Assert.assertTrue(page.isOnSearchPage(), "same city must not search; URL: " + page.currentUrl());
    }
}
