package com.cleartrip.tests;

import com.cleartrip.base.BaseTest;
import com.cleartrip.pages.HotelResultsPage;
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
import java.time.format.DateTimeFormatter;

@Epic("Cleartrip web")
@Feature("Hotels")
@Story("End-to-end journeys")
public class HotelE2ETest extends BaseTest {
    private static final DateTimeFormatter URL_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "TC_E2E_06: search hotels in Panaji, filter by star category, open a hotel")
    public void tcE2E06_searchFilterAndOpenHotel() {
        LocalDate checkIn = DateUtils.daysFromToday(14);
        LocalDate checkOut = DateUtils.daysFromToday(15);
        new HotelSearchPage(driver).open()
                .setLocation("Goa", "Panaji")
                .pickCheckIn(checkIn).pickCheckOut(checkOut)
                .clickSearch();

        HotelResultsPage results = new HotelResultsPage(driver).waitForResults();
        Assert.assertTrue(results.headingText().contains("Panaji"), "heading: " + results.headingText());
        Assert.assertEquals(results.urlParam("chk_in"), checkIn.format(URL_DATE), "check-in in URL");
        Assert.assertEquals(results.urlParam("chk_out"), checkOut.format(URL_DATE), "check-out in URL");
        Assert.assertTrue(results.headerContains("1 room, 2 guests"), "header shows guests");
        Assert.assertTrue(results.hotelCount() > 0, "hotel cards listed");

        int before = results.hotelCount();
        results.openChip("Star category").chooseOption("4-star");
        results.waitForUrlParam("starFilter", "4");
        Assert.assertTrue(results.hotelCount() > 0, "hotels remain after star filter (before: " + before + ")");
        // Only the search's own results count: sponsored "Deal of the day" cards and the unfiltered
        // "Other hotels near ..." section after the last match ignore the star filter, so they are excluded.
        var organic = results.organicHotelTexts();
        Assert.assertFalse(organic.isEmpty(), "organic hotels listed");
        for (String card : organic) {
            Assert.assertTrue(card.contains("4-star"), "every listed hotel is 4-star: " + card);
        }

        String href = results.firstHotelHref();
        Assert.assertTrue(href.contains("/hotels/details/"), "first card links to a hotel detail page: " + href);
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_E2E_07: 2 rooms, 4 adults, 3 nights, sort")
    public void tcE2E07_multiRoomLongerStay() {
        LocalDate checkIn = DateUtils.daysFromToday(14);
        LocalDate checkOut = DateUtils.daysFromToday(17);
        HotelSearchPage search = new HotelSearchPage(driver).open()
                .setLocation("Goa", "Panaji")
                .pickCheckIn(checkIn).pickCheckOut(checkOut)
                .chooseGuests("2 Rooms, 4 Adults");
        Assert.assertEquals(search.guestsSummary(), "2 Rooms, 4 Adults");
        search.clickSearch();

        HotelResultsPage results = new HotelResultsPage(driver).waitForResults();
        Assert.assertEquals(results.urlParam("chk_in"), checkIn.format(URL_DATE));
        Assert.assertEquals(results.urlParam("chk_out"), checkOut.format(URL_DATE));
        Assert.assertTrue(results.headerContains("2 rooms, 4 guests"), "header shows 2 rooms, 4 guests");

        results.openChip("Sort by").chooseOption("Price: Low to High");
        results.waitForResults();
        Assert.assertTrue(results.hotelCount() > 0, "hotels listed after sorting");
    }
}
