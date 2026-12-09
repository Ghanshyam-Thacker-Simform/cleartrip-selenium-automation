package com.cleartrip.tests;

import com.cleartrip.base.BaseTest;
import com.cleartrip.pages.BusResultsPage;
import com.cleartrip.pages.BusSearchPage;
import com.cleartrip.utils.DateUtils;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Epic("Cleartrip web")
@Feature("Buses")
@Story("End-to-end journeys")
public class BusE2ETest extends BaseTest {

    private BusResultsPage searchMumbaiToPune(LocalDate date) {
        new BusSearchPage(driver).open().setFrom("Mumbai").setTo("Pune").pickDate(date).clickSearch();
        return new BusResultsPage(driver).waitForResults();
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_E2E_08: Mumbai -> Pune, AC + Sleeper, Cheapest, Select seat")
    public void tcE2E08_searchFilterSortAndSelectSeat() {
        LocalDate date = DateUtils.daysFromToday(7);
        BusResultsPage results = searchMumbaiToPune(date);
        Assert.assertEquals(results.urlParam("fromCityName"), "Mumbai");
        Assert.assertEquals(results.urlParam("toCityName"), "Pune");
        Assert.assertEquals(results.urlParam("journeyDate"), date.toString(), "journey date in URL");

        int all = results.foundCount();
        results.applyPill("AC").applyPill("Sleeper");
        results.waitForResults();
        Assert.assertTrue(results.foundCount() < all, "filters reduce the list");

        results.sortByCheapest().waitForResults();
        List<Integer> fares = results.visibleFares();
        List<Integer> sorted = new ArrayList<>(fares);
        Collections.sort(sorted);
        Assert.assertEquals(fares, sorted, "cheapest first");

        // The seat map cannot be opened from an automated session (the site answers the click with
        // "Something went wrong"), so the flow is verified up to a ready Select seat button.
        Assert.assertTrue(results.isSelectSeatReadyOnFirstBus(), "Select seat is enabled on the first bus");
        Assert.assertTrue(results.firstBusSeatsLabel().contains("seats available"),
                "first bus shows seat availability: " + results.firstBusSeatsLabel());
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_E2E_09: departure-time filter and date tab")
    public void tcE2E09_departureWindowAndDateTab() {
        LocalDate date = DateUtils.daysFromToday(7);
        BusResultsPage results = searchMumbaiToPune(date);

        results.applyDepartureWindow("6PM - 12AM").waitForResults();
        for (String time : results.visibleDepartureTimes()) {
            Assert.assertTrue(time.toUpperCase().endsWith("PM") && !time.startsWith("12:") && !time.startsWith("1:") && !time.startsWith("2:")
                            && !time.startsWith("3:") && !time.startsWith("4:") && !time.startsWith("5:"),
                    "departure " + time + " is within 6PM-12AM");
        }

        results.clickDateTab(date.plusDays(1));
        results.waitForResults();
        Assert.assertEquals(results.urlParam("journeyDate"), date.plusDays(1).toString(), "URL date after tab click");
    }
}
