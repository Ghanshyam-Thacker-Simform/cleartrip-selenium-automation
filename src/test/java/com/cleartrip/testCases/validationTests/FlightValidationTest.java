package com.cleartrip.testCases.validationTests;

import com.cleartrip.pageObjectModel.flightPages.*;
import com.cleartrip.pageObjectModel.flightPages.FlightSearchPage.*;
import com.cleartrip.testData.*;
import com.cleartrip.testFixtures.*;
import io.qameta.allure.*;
import org.testng.annotations.*;
import java.time.*;

import static com.cleartrip.testData.TestDataFactory.*;
import static com.cleartrip.testHelpers.DateHelper.*;
import static org.testng.Assert.*;

@Feature("Flights")
@Story("Validation rules (negative cases)")
public class FlightValidationTest extends BaseTest {

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "TC_CRIT_01: same origin and destination is blocked with a message")
    public void tcCrit01_sameOriginAndDestination() {
        FlightTrip trip = sameAirportFlightTrip();
        FlightSearchPage search = new FlightSearchPage(driver).open().selectOneWay()
                .setFrom(trip.fromQuery(), trip.fromCode())
                .setTo(trip.toQuery(), trip.toCode());
        search.clickSearch();

        assertTrue(search.isSameCityErrorShown(), "'cannot be same' message should be shown");
        assertTrue(search.isOnSearchPage(), "should stay on the search page: " + search.currentUrl());
    }

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "TC_CRIT_02: return date before departure is not selectable")
    public void tcCrit02_returnBeforeDeparture() {
        FlightTrip trip = flightTrip();
        LocalDate departure = trip.departure();
        FlightSearchPage search = new FlightSearchPage(driver).open().selectRoundTrip()
                .setFrom(trip.fromQuery(), trip.fromCode())
                .setTo(trip.toQuery(), trip.toCode())
                .pickDepartureDate(departure);
        search.openReturnCalendar();

        assertTrue(search.isDaySelectable(departure.plusDays(1)));
        assertFalse(search.isDaySelectable(departure.minusDays(3)), "a date before departure should be disabled");
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_CRIT_03: past departure date is not selectable")
    public void tcCrit03_pastDeparture() {
        FlightSearchPage search = new FlightSearchPage(driver).open().selectOneWay();
        search.openDepartureCalendar();

        assertTrue(search.isDaySelectable(daysFromToday(1)));
        assertFalse(search.isDaySelectable(daysFromToday(-1)), "yesterday should be disabled");
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_CRIT_04: empty route does not produce flight results")
    public void tcCrit04_emptyRoute() {
        FlightSearchPage search = new FlightSearchPage(driver).open().selectOneWay();
        assertEquals(search.searchButtonLabel(), "Explore");
        search.clickSearch();

        assertTrue(search.isOnExplorePage(), "expected the Explore page, got " + search.currentUrl());
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_CRIT_05: passenger limits are enforced")
    public void tcCrit05_passengerLimits() {
        FlightSearchPage search = new FlightSearchPage(driver).open().openPassengerSelector();
        assertEquals(search.passengerCount(PassengerType.ADULTS), 1);
        assertFalse(search.canRemovePassenger(PassengerType.ADULTS), "adults should not go below 1");

        search.addPassenger(PassengerType.INFANTS);
        assertFalse(search.canAddPassenger(PassengerType.INFANTS), "infants should not exceed adults");

        for (int i = 0; i < 20 && search.canAddPassenger(PassengerType.ADULTS); i++) {
            search.addPassenger(PassengerType.ADULTS);
        }
        int adults = search.passengerCount(PassengerType.ADULTS);
        assertTrue(adults >= 2 && adults <= 9, "unexpected adult limit: " + adults);
    }

    @Severity(SeverityLevel.MINOR)
    @Test(description = "TC_CRIT_06: swap exchanges From and To")
    public void tcCrit06_swapAirports() {
        FlightTrip trip = flightTrip();
        FlightSearchPage search = new FlightSearchPage(driver).open().selectOneWay()
                .setFrom(trip.fromQuery(), trip.fromCode())
                .setTo(trip.toQuery(), trip.toCode());
        String from = search.fromValue();
        String to = search.toValue();

        search.swapAirports();
        assertEquals(search.fromValue(), to);
        assertEquals(search.toValue(), from);
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_CRIT_07: gibberish airport text yields no suggestions")
    public void tcCrit07_invalidAirportText() {
        FlightSearchPage search = new FlightSearchPage(driver).open();
        assertFalse(search.suggestionsOfferedFor(unknownAirport()), "no suggestion expected for gibberish");
    }
}
