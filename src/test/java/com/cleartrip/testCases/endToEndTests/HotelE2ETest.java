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

    private HotelResultsPage searchOneNight() {
        new HotelSearchPage(driver).open()
                .setLocation(hotel.locationQuery(), hotel.locationOption())
                .pickCheckIn(checkIn)
                .pickCheckOut(checkIn.plusDays(1))
                .clickSearch();
        return new HotelResultsPage(driver).waitForResults();
    }

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "TC_E2E_11: open a hotel from the results and see its rooms")
    public void tcE2E11_openHotelDetails() {
        HotelResultsPage results = searchOneNight();
        String link = results.hotelLink(0);
        String card = results.hotelCardText(link);

        HotelDetailsPage details = results.openHotel(link);
        assertTrue(card.contains(details.hotelName()), "opened '" + details.hotelName() + "' from card: " + card);
        assertTrue(details.headerShowsDate(checkIn), "check-in date should carry over");
        assertTrue(details.headerShowsDate(checkIn.plusDays(1)), "check-out date should carry over");
        assertTrue(details.headerShows("1 room, 2 guests"), "guests should carry over");
        assertTrue(details.bookButtonCount() > 0, "at least one room should be bookable");
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_E2E_12: filter a hotel's rooms by free breakfast")
    public void tcE2E12_filterRoomsByBreakfast() {
        HotelResultsPage results = searchOneNight();
        String resultsTab = driver.getWindowHandle();
        HotelDetailsPage details = null;
        // not every hotel sells both kinds of plan, so take the first of the top five that does
        for (int i = 0; i < 5 && details == null; i++) {
            driver.switchTo().window(resultsTab);
            HotelDetailsPage candidate = results.openHotel(results.hotelLink(i));
            if (candidate.hasBreakfastFilter() && candidate.hasPlanWithoutMeals()) details = candidate;
        }
        assertNotNull(details, "none of the first five hotels has plans both with and without breakfast");

        details.filterByFreeBreakfast();
        for (String plan : details.roomPlans()) {
            String text = plan.toLowerCase();
            assertTrue(text.contains("breakfast") || text.contains("all meals"), "plan without breakfast: " + plan);
        }
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_E2E_13: guest rating filter, then clear all filters")
    public void tcE2E13_guestRatingAndClearFilters() {
        HotelResultsPage results = searchOneNight();
        results.openChip("Guest ratings").chooseOption("4 & above");
        results.waitForUrlParam("taStarRating", "4-5");

        List<Double> ratings = results.guestRatings();
        assertFalse(ratings.isEmpty(), "no rated hotels left after the filter");
        assertTrue(ratings.stream().allMatch(r -> r >= 4), "rated below 4: " + ratings);

        results.clearAllFilters().waitForUrlParam("taStarRating", null);
        assertFalse(results.matchingHotelTexts().isEmpty(), "hotels should still be listed after clearing");
    }
}
