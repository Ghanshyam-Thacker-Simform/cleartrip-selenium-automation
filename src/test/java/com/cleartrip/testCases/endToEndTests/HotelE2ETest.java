package com.cleartrip.testCases.endToEndTests;

import com.cleartrip.pageObjectModel.hotelPages.*;
import com.cleartrip.testData.TestData.*;
import com.cleartrip.testFixtures.*;
import io.qameta.allure.*;
import org.testng.annotations.*;
import java.time.*;
import java.util.*;

import static com.cleartrip.testHelpers.DateHelper.*;
import static org.testng.Assert.*;

@Feature("Hotels")
@Story("End-to-end journeys")
public class HotelE2ETest extends BaseTest {
    private final HotelData hotel = testData.hotel();
    private final LocalDate checkIn = daysFromToday(hotel.checkInDaysFromToday());

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "TC_E2E_06: search hotels in Panaji and filter by star category")
    public void tcE2E06_searchAndFilterByStars() {
        LocalDate checkOut = checkIn.plusDays(1);
        new HotelSearchPage(driver).open()
                .setLocation(hotel.locationQuery(), hotel.locationOption())
                .pickCheckIn(checkIn)
                .pickCheckOut(checkOut)
                .clickSearch();

        HotelResultsPage results = new HotelResultsPage(driver).waitForResults();
        assertTrue(results.headingText().contains(hotel.locationOption()), results.headingText());
        assertEquals(results.urlParam("chk_in"), checkIn.format(URL_DATE));
        assertEquals(results.urlParam("chk_out"), checkOut.format(URL_DATE));
        assertTrue(results.headerContains("1 room, 2 guests"), "header should show 1 room, 2 guests");

        results.openChip("Star category").chooseOption("4-star");
        results.waitForUrlParam("starFilter", "4");
        List<String> hotels = results.matchingHotelTexts();
        assertFalse(hotels.isEmpty(), "no hotels left after the star filter");
        for (String card : hotels) {
            assertTrue(card.contains("4-star"), "not a 4-star hotel: " + card);
        }
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_E2E_07: 2 rooms, 4 adults, 3 nights, sort by price")
    public void tcE2E07_multiRoomLongerStay() {
        LocalDate checkOut = checkIn.plusDays(3);
        HotelSearchPage search = new HotelSearchPage(driver).open()
                .setLocation(hotel.locationQuery(), hotel.locationOption())
                .pickCheckIn(checkIn)
                .pickCheckOut(checkOut)
                .chooseGuests("2 Rooms, 4 Adults");
        assertEquals(search.guestsSummary(), "2 Rooms, 4 Adults");
        search.clickSearch();

        HotelResultsPage results = new HotelResultsPage(driver).waitForResults();
        assertEquals(results.urlParam("chk_in"), checkIn.format(URL_DATE));
        assertEquals(results.urlParam("chk_out"), checkOut.format(URL_DATE));
        assertTrue(results.headerContains("2 rooms, 4 guests"), "header should show 2 rooms, 4 guests");

        results.openChip("Sort by").chooseOption("Price: Low to High");
        results.waitForResults();
    }
}
