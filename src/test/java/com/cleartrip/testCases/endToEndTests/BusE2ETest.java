package com.cleartrip.testCases.endToEndTests;

import com.cleartrip.pageObjectModel.busPages.*;
import com.cleartrip.testData.*;
import com.cleartrip.testFixtures.*;
import io.qameta.allure.*;
import org.testng.annotations.*;
import java.time.*;
import java.time.format.*;
import java.util.*;

import static com.cleartrip.testData.TestDataFactory.*;
import static org.testng.Assert.*;

@Feature("Buses")
@Story("End-to-end journeys")
public class BusE2ETest extends BaseTest {
    private static final DateTimeFormatter BUS_TIME = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);

    private BusResultsPage search(BusTrip trip) {
        new BusSearchPage(driver).open().setFrom(trip.from()).setTo(trip.to()).pickDate(trip.date()).clickSearch();
        return new BusResultsPage(driver).waitForResults();
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_E2E_06: Mumbai -> Pune, AC + Sleeper, Cheapest, Select seat")
    public void tcE2E06_searchFilterSortAndSelectSeat() {
        BusTrip trip = busTrip();
        BusResultsPage results = search(trip);
        assertEquals(results.urlParam("fromCityName"), trip.from());
        assertEquals(results.urlParam("toCityName"), trip.to());
        assertEquals(results.urlParam("journeyDate"), trip.date().toString());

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
    @Test(description = "TC_E2E_07: departure-time filter and date tab")
    public void tcE2E07_departureWindowAndDateTab() {
        BusTrip trip = busTrip();
        BusResultsPage results = search(trip);

        results.applyDepartureWindow("6PM - 12AM").waitForResults();
        for (String time : results.visibleDepartureTimes()) {
            assertTrue(LocalTime.parse(time.toUpperCase(), BUS_TIME).getHour() >= 18, "departs outside 6PM-12AM: " + time);
        }

        LocalDate nextDay = trip.date().plusDays(1);
        results.clickDateTab(nextDay);
        results.waitForResults();
        assertEquals(results.urlParam("journeyDate"), nextDay.toString());
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_E2E_08: swap the cities and search the return trip")
    public void tcE2E08_swapCitiesForReturnTrip() {
        BusTrip trip = busTrip();
        BusTrip returnTrip = trip.reversed();
        BusSearchPage search = new BusSearchPage(driver).open().setFrom(trip.from()).setTo(trip.to()).swapCities();
        assertEquals(search.fromValue(), returnTrip.from());
        assertEquals(search.toValue(), returnTrip.to());

        search.pickDate(returnTrip.date()).clickSearch();
        BusResultsPage results = new BusResultsPage(driver).waitForResults();
        assertEquals(results.urlParam("fromCityName"), returnTrip.from());
        assertEquals(results.urlParam("toCityName"), returnTrip.to());
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_E2E_09: filter by bus operator, then remove the filter")
    public void tcE2E09_operatorFilter() {
        BusResultsPage results = search(busTrip());
        int allBuses = results.foundCount();
        String operator = results.firstOperatorOption();

        results.toggleFirstOperator().waitForResults();
        assertTrue(results.foundCount() < allBuses, "the filter should reduce the list");
        assertEquals(results.visibleOperators(), List.of(operator));

        results.toggleFirstOperator().waitForResults();
        assertEquals(results.foundCount(), allBuses, "removing the filter should bring every bus back");
    }
}
