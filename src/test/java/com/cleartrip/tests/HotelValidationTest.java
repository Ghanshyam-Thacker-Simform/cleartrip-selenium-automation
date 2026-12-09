package com.cleartrip.tests;

import com.cleartrip.base.BaseTest;
import com.cleartrip.pages.HotelSearchPage;
import com.cleartrip.utils.DateUtils;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.LocalDate;

@Epic("Cleartrip web")
@Feature("Hotels")
@Story("Validation rules (negative cases)")
public class HotelValidationTest extends BaseTest {

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_CRIT_08: blank location does not search")
    public void tcCrit08_blankLocation() {
        HotelSearchPage page = new HotelSearchPage(driver).open();
        page.clickSearch();
        Assert.assertTrue(page.isOnSearchPage(), "must stay on the form; URL: " + page.currentUrl());
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_CRIT_09: past dates and check-out rules")
    public void tcCrit09_dateRules() {
        HotelSearchPage page = new HotelSearchPage(driver).open().setLocation("Goa", "Panaji");
        page.openCheckInCalendar();
        Assert.assertTrue(page.isDaySelectable(LocalDate.now().plusDays(1)), "control: tomorrow selectable");
        Assert.assertFalse(page.isDaySelectable(LocalDate.now().minusDays(1)), "yesterday not selectable");

        LocalDate checkIn = DateUtils.daysFromToday(14);
        page.pickCheckIn(checkIn);
        Assert.assertTrue(page.isDaySelectable(checkIn.plusDays(1)), "control: day after check-in selectable");
        Assert.assertFalse(page.isDaySelectable(checkIn.minusDays(1)), "day before check-in not selectable");
    }
}
