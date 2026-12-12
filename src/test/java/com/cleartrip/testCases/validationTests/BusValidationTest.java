package com.cleartrip.testCases.validationTests;

import com.cleartrip.pageObjectModel.busPages.*;
import com.cleartrip.testFixtures.*;
import io.qameta.allure.*;
import org.testng.annotations.*;

import static org.testng.Assert.*;

@Feature("Buses")
@Story("Validation rules (negative cases)")
public class BusValidationTest extends BaseTest {

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_CRIT_10: same or blank source/destination does not search")
    public void tcCrit10_sameOrBlankLocations() {
        String city = testData.bus().from();
        BusSearchPage search = new BusSearchPage(driver).open();
        search.clickSearch();
        assertTrue(search.isOnSearchPage(), "blank fields should not search: " + search.currentUrl());

        search.setFrom(city).setTo(city).clickSearch();
        assertTrue(search.isOnSearchPage(), "same city should not search: " + search.currentUrl());
    }
}
