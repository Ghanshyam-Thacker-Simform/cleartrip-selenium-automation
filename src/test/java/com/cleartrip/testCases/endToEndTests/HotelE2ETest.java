package com.cleartrip.testCases.endToEndTests;

import com.cleartrip.pageObjectModel.hotelPages.*;
import com.cleartrip.testData.*;
import com.cleartrip.testFixtures.*;
import io.qameta.allure.*;
import org.testng.annotations.*;
import java.util.*;

import static com.cleartrip.testData.TestDataFactory.*;
import static com.cleartrip.testHelpers.DateHelper.*;
import static org.testng.Assert.*;

@Feature("Hotels")
@Story("End-to-end journeys")
public class HotelE2ETest extends BaseTest {

    private HotelSearchPage fillSearchForm(HotelStay stay) {
        return new HotelSearchPage(driver).open()
                .setLocation(stay.locationQuery(), stay.city())
                .pickCheckIn(stay.checkIn())
                .pickCheckOut(stay.checkOut());
    }

    private HotelResultsPage search(HotelStay stay) {
        fillSearchForm(stay).clickSearch();
        return new HotelResultsPage(driver).waitForResults();
    }

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "TC_E2E_01: search hotels in Panaji and filter by star category")
    public void tcE2E01_searchAndFilterByStars() {
        HotelStay stay = oneNightStay();
        HotelResultsPage results = search(stay);
        assertTrue(results.headingText().contains(stay.city()), results.headingText());
        assertEquals(results.urlParam("chk_in"), stay.checkIn().format(URL_DATE));
        assertEquals(results.urlParam("chk_out"), stay.checkOut().format(URL_DATE));
        assertTrue(results.headerContains(stay.guestsInHeader()), "header should show " + stay.guestsInHeader());

        results.openChip("Star category").chooseOption("4-star");
        results.waitForUrlParam("starFilter", "4");
        List<String> hotels = results.matchingHotelTexts();
        assertFalse(hotels.isEmpty(), "no hotels left after the star filter");
        for (String card : hotels) {
            assertTrue(card.contains("4-star"), "not a 4-star hotel: " + card);
        }
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_E2E_02: 2 rooms, 4 adults, 3 nights, sort by price")
    public void tcE2E02_multiRoomLongerStay() {
        HotelStay stay = twoRoomStay();
        HotelSearchPage search = fillSearchForm(stay).chooseGuests(stay.guestsOption());
        assertEquals(search.guestsSummary(), stay.guestsOption());
        search.clickSearch();

        HotelResultsPage results = new HotelResultsPage(driver).waitForResults();
        assertEquals(results.urlParam("chk_in"), stay.checkIn().format(URL_DATE));
        assertEquals(results.urlParam("chk_out"), stay.checkOut().format(URL_DATE));
        assertTrue(results.headerContains(stay.guestsInHeader()), "header should show " + stay.guestsInHeader());

        results.openChip("Sort by").chooseOption("Price: Low to High");
        results.waitForResults();
    }

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "TC_E2E_03: open a hotel from the results and see its rooms")
    public void tcE2E03_openHotelDetails() {
        HotelStay stay = oneNightStay();
        HotelResultsPage results = search(stay);
        String link = results.hotelLink(0);
        String card = results.hotelCardText(link);

        HotelDetailsPage details = results.openHotel(link);
        assertTrue(card.contains(details.hotelName()), "opened '" + details.hotelName() + "' from card: " + card);
        assertTrue(details.headerShowsDate(stay.checkIn()), "check-in date should carry over");
        assertTrue(details.headerShowsDate(stay.checkOut()), "check-out date should carry over");
        assertTrue(details.headerShows(stay.guestsInHeader()), "guests should carry over");
        assertTrue(details.bookButtonCount() > 0, "at least one room should be bookable");
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_E2E_04: filter a hotel's rooms by free breakfast")
    public void tcE2E04_filterRoomsByBreakfast() {
        HotelResultsPage results = search(oneNightStay());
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
    @Test(description = "TC_E2E_05: guest rating filter, then clear all filters")
    public void tcE2E05_guestRatingAndClearFilters() {
        HotelResultsPage results = search(oneNightStay());
        results.openChip("Guest ratings").chooseOption("4 & above");
        results.waitForUrlParam("taStarRating", "4-5");

        List<Double> ratings = results.guestRatings();
        assertFalse(ratings.isEmpty(), "no rated hotels left after the filter");
        assertTrue(ratings.stream().allMatch(r -> r >= 4), "rated below 4: " + ratings);

        results.clearAllFilters().waitForUrlParam("taStarRating", null);
        assertFalse(results.matchingHotelTexts().isEmpty(), "hotels should still be listed after clearing");
    }
}
