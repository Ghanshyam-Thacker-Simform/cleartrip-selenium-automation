package com.cleartrip.testCases.endToEndTests;

import com.cleartrip.pageObjectModel.flightPages.*;
import com.cleartrip.pageObjectModel.flightPages.FlightSearchPage.*;
import com.cleartrip.testData.TestData.*;
import com.cleartrip.testFixtures.*;
import io.qameta.allure.*;
import org.testng.*;
import org.testng.annotations.*;
import java.time.*;
import java.util.*;

import static com.cleartrip.testHelpers.DateHelper.*;
import static org.testng.Assert.*;

@Feature("Flights")
@Story("End-to-end journeys")
public class FlightE2ETest extends BaseTest {
    private final FlightData flight = testData.flight();
    private final LocalDate departure = daysFromToday(flight.departureDaysFromToday());
    private final LocalDate returnDate = daysFromToday(flight.returnDaysFromToday());

    private FlightSearchPage searchForm() {
        return new FlightSearchPage(driver).open()
                .setFrom(flight.fromQuery(), flight.fromCode())
                .setTo(flight.toQuery(), flight.toCode());
    }

    private FlightResultsPage searchOneWay() {
        searchForm().selectOneWay().pickDepartureDate(departure).clickSearch();
        return new FlightResultsPage(driver).waitForResults();
    }

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "TC_E2E_01: one-way search, Non Stop filter, Book -> fare pop-up")
    public void tcE2E01_oneWaySearchFilterAndSelect() {
        FlightResultsPage results = searchOneWay();
        assertEquals(results.urlParam("from"), flight.fromCode());
        assertEquals(results.urlParam("to"), flight.toCode());
        assertEquals(results.urlParam("depart_date"), departure.format(URL_DATE));

        results.applyStopsFilter("Non Stop").waitForResults();
        results.bookFirstFlight();

        // the itinerary page after Continue errors out for automated sessions, so stop at the fare pop-up
        assertTrue(results.isFareModalDisplayed(), "fare pop-up should open after Book");

    }

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "TC_E2E_02: round trip - two result lists and one combined total")
    public void tcE2E02_roundTripCombinedFare() {
        searchForm().selectRoundTrip().pickDepartureDate(departure).pickReturnDate(returnDate).clickSearch();
        FlightResultsPage results = new FlightResultsPage(driver).waitForResults();
        assertEquals(results.urlParam("rnd_one"), "R");
        assertEquals(results.urlParam("return_date"), returnDate.format(URL_DATE));

        results.selectCard(0, 1).selectCard(1, 1);
        assertTrue(results.isCardSelected(0, 1), "onward flight should be selected");
        assertTrue(results.isCardSelected(1, 1), "return flight should be selected");
        assertTrue(results.isBookBarShown(), "combined Book bar should be shown");
        int expectedTotal = results.priceOf(results.cards(0).get(1)) + results.priceOf(results.cards(1).get(1));
        assertEquals(results.bookBarTotal(), expectedTotal);
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_E2E_03: 2 adults, 1 child, 1 infant, Business class")
    public void tcE2E03_passengersAndCabin() {
        FlightSearchPage search = searchForm().selectOneWay().pickDepartureDate(departure)
                .openPassengerSelector()
                .addPassenger(PassengerType.ADULTS)
                .addPassenger(PassengerType.CHILDREN)
                .addPassenger(PassengerType.INFANTS)
                .selectCabin("Business class")
                .closePassengerSelector();
        assertTrue(search.passengerSummary().contains("Business"), search.passengerSummary());
        search.clickSearch();

        FlightResultsPage results = new FlightResultsPage(driver).waitForResults();
        assertEquals(results.urlParam("adults"), "2");
        assertEquals(results.urlParam("childs"), "1");
        assertEquals(results.urlParam("infants"), "1");
        assertEquals(results.urlParam("class"), "Business");
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_E2E_04: change date from the results date strip")
    public void tcE2E04_changeDateFromStrip() {
        FlightResultsPage results = searchOneWay();
        boolean hasStrip = results.hasDateStrip(); // one results layout has no strip: use its search form instead

        LocalDate nextDay = departure.plusDays(1);
        assertTrue(changeDate(results, nextDay, hasStrip), "could not change the date to " + nextDay);
        results.waitForResults();
        assertEquals(results.urlParam("depart_date"), nextDay.format(URL_DATE));

        assertTrue(changeDate(results, departure, hasStrip), "could not change the date back to " + departure);
        results.waitForResults();
        assertEquals(results.urlParam("depart_date"), departure.format(URL_DATE));
    }

    private boolean changeDate(FlightResultsPage results, LocalDate date, boolean hasStrip) {
        return hasStrip ? results.clickDate(date) : results.changeDateFromSearchForm(date);
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_E2E_05: airline + stops filter, sort by price, clear filters")
    public void tcE2E05_filtersAndSort() {
        FlightResultsPage results = searchOneWay();
        int before = results.shownCount();
        String airline = results.airlineOf(results.cards(0).get(0));

        results.applyAirlineFilter(airline).waitForResults();
        results.applyStopsFilter("Non Stop").waitForResults();
        assertTrue(results.shownCount() < before, "filters should reduce the result count");
        assertEquals(results.visibleAirlines(0), List.of(airline));

        results.sortByPrice().waitForResults();
        List<Integer> prices = results.visiblePrices(0);
        boolean ascending = prices.equals(prices.stream().sorted().toList());
        boolean descending = prices.equals(prices.stream().sorted(Comparator.reverseOrder()).toList());
        assertTrue(ascending || descending, "prices are not sorted: " + prices);

        results.clearAllFilters().waitForResults();
        assertTrue(results.shownCount() >= before - 1, "clearing filters should restore the results");
    }
}
