package com.cleartrip.testCases.validationTests;

import com.cleartrip.pageObjectModel.hotelPages.*;
import com.cleartrip.testData.*;
import com.cleartrip.testFixtures.*;
import io.qameta.allure.*;
import org.testng.annotations.*;
import java.time.*;

import static com.cleartrip.testData.TestDataFactory.*;
import static com.cleartrip.testHelpers.DateHelper.*;
import static org.testng.Assert.*;

@Feature("Hotels")
@Story("Validation rules (negative cases)")
public class HotelValidationTest extends BaseTest {

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_CRIT_08: blank location does not search")
    public void tcCrit08_blankLocation() {
        HotelSearchPage search = new HotelSearchPage(driver).open();
        search.clickSearch();
        assertTrue(search.isOnSearchPage(), "should stay on the search form: " + search.currentUrl());
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_CRIT_09: past dates and check-out rules")
    public void tcCrit09_dateRules() {
        HotelStay stay = oneNightStay();
        HotelSearchPage search = new HotelSearchPage(driver).open()
                .setLocation(stay.locationQuery(), stay.city());
        search.openCheckInCalendar();
        assertTrue(search.isDaySelectable(daysFromToday(1)));
        assertFalse(search.isDaySelectable(daysFromToday(-1)), "yesterday should be disabled");

        LocalDate checkIn = stay.checkIn();
        search.pickCheckIn(checkIn);
        assertTrue(search.isDaySelectable(checkIn.plusDays(1)));
        assertFalse(search.isDaySelectable(checkIn.minusDays(1)), "check-out before check-in should be disabled");
    }
}
