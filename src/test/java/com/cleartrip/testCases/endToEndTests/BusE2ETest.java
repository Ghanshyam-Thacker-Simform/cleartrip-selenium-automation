package com.cleartrip.testCases.endToEndTests;

import com.cleartrip.pageObjectModel.busPages.*;
import com.cleartrip.testData.TestData.*;
import com.cleartrip.testFixtures.*;
import io.qameta.allure.*;
import org.testng.annotations.*;
import java.time.*;
import java.time.format.*;
import java.util.*;

import static com.cleartrip.testHelpers.DateHelper.*;
import static org.testng.Assert.*;

@Feature("Buses")
@Story("End-to-end journeys")
public class BusE2ETest extends BaseTest {
    private static final DateTimeFormatter BUS_TIME = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);

    private final BusData bus = testData.bus();
    private final LocalDate journeyDate = daysFromToday(bus.journeyDaysFromToday());

    private BusResultsPage search() {
        new BusSearchPage(driver).open().setFrom(bus.from()).setTo(bus.to()).pickDate(journeyDate).clickSearch();
        return new BusResultsPage(driver).waitForResults();
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_E2E_08: Mumbai -> Pune, AC + Sleeper, Cheapest, Select seat")
    public void tcE2E08_searchFilterSortAndSelectSeat() {
        BusResultsPage results = search();
        assertEquals(results.urlParam("fromCityName"), bus.from());
        assertEquals(results.urlParam("toCityName"), bus.to());
        assertEquals(results.urlParam("journeyDate"), journeyDate.toString());

        int allBuses = results.foundCount();
        results.applyFilter("AC").applyFilter("Sleeper").waitForResults();
        assertTrue(results.foundCount() < allBuses, "filters should reduce the list");

        results.sortByCheapest().waitForResults();
        List<Integer> fares = results.visibleFares();
        assertEquals(fares, fares.stream().sorted().toList(), "fares are not cheapest first");

        // the seat map refuses to open for automated sessions, so stop at an enabled Select seat button
        assertTrue(results.isSelectSeatEnabled(), "Select seat should be enabled");
        assertTrue(results.firstBusSeatsLabel().contains("seats available"), results.firstBusSeatsLabel());
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_E2E_09: departure-time filter and date tab")
    public void tcE2E09_departureWindowAndDateTab() {
        BusResultsPage results = search();

        results.applyDepartureWindow("6PM - 12AM").waitForResults();
        for (String time : results.visibleDepartureTimes()) {
            assertTrue(LocalTime.parse(time.toUpperCase(), BUS_TIME).getHour() >= 18, "departs outside 6PM-12AM: " + time);
        }

        LocalDate nextDay = journeyDate.plusDays(1);
        results.clickDateTab(nextDay);
        results.waitForResults();
        assertEquals(results.urlParam("journeyDate"), nextDay.toString());
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_E2E_14: swap the cities and search the return trip")
    public void tcE2E14_swapCitiesForReturnTrip() {
        BusSearchPage search = new BusSearchPage(driver).open().setFrom(bus.from()).setTo(bus.to()).swapCities();
        assertEquals(search.fromValue(), bus.to());
        assertEquals(search.toValue(), bus.from());

        search.pickDate(journeyDate).clickSearch();
        BusResultsPage results = new BusResultsPage(driver).waitForResults();
        assertEquals(results.urlParam("fromCityName"), bus.to());
        assertEquals(results.urlParam("toCityName"), bus.from());
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_E2E_15: filter by bus operator, then remove the filter")
    public void tcE2E15_operatorFilter() {
        BusResultsPage results = search();
        int allBuses = results.foundCount();
        String operator = results.firstOperatorOption();

        results.toggleFirstOperator().waitForResults();
        assertTrue(results.foundCount() < allBuses, "the filter should reduce the list");
        assertEquals(results.visibleOperators(), List.of(operator));

        results.toggleFirstOperator().waitForResults();
        assertEquals(results.foundCount(), allBuses, "removing the filter should bring every bus back");
    }
}
