package com.cleartrip.tests;

import com.cleartrip.base.BaseTest;
import com.cleartrip.config.Config;
import com.cleartrip.pages.FlightResultsPage;
import com.cleartrip.pages.FlightSearchPage;
import com.cleartrip.pages.FlightSearchPage.PassengerType;
import com.cleartrip.utils.DateUtils;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Epic("Cleartrip web")
@Feature("Flights")
@Story("End-to-end journeys")
public class FlightE2ETest extends BaseTest {
    private static final DateTimeFormatter URL_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private LocalDate departure() { return DateUtils.daysFromToday(Config.getInt("departureOffsetDays")); }

    private LocalDate returnDate() { return DateUtils.daysFromToday(Config.getInt("returnOffsetDays")); }

    private FlightSearchPage bomToDel() {
        return new FlightSearchPage(driver).open().setFrom("Mumbai", "BOM").setTo("Delhi", "DEL");
    }

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "TC_E2E_01: one-way search, Non Stop filter, Book -> fare pop-up")
    public void tcE2E01_oneWaySearchFilterAndSelect() {
        bomToDel().selectOneWay().pickDepartureDate(departure()).clickSearch();

        FlightResultsPage results = new FlightResultsPage(driver).waitForResults();
        Assert.assertEquals(results.urlParam("from"), "BOM", "origin in URL");
        Assert.assertEquals(results.urlParam("to"), "DEL", "destination in URL");
        Assert.assertEquals(results.urlParam("depart_date"), departure().format(URL_DATE), "date in URL");
        Assert.assertTrue(results.visibleFlightCount() > 0, "flight cards listed");

        results.applyStopsFilter("Non Stop").waitForResults();
        Assert.assertTrue(results.visibleFlightCount() > 0, "results remain after Non Stop");

        results.bookFirstFlight();
        // The next page (itinerary) returns a server error for automated sessions, so we verify up to the
        // fare pop-up and do not click Continue.
        Assert.assertTrue(results.isFareModalDisplayed(), "fare pop-up opens after Book");
    }

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "TC_E2E_02: round trip - two result lists and one combined total")
    public void tcE2E02_roundTripCombinedFare() {
        bomToDel().selectRoundTrip().pickDepartureDate(departure()).pickReturnDate(returnDate()).clickSearch();

        FlightResultsPage results = new FlightResultsPage(driver).waitForResults();
        Assert.assertEquals(results.urlParam("rnd_one"), "R", "round-trip flag in URL");
        Assert.assertEquals(results.urlParam("return_date"), returnDate().format(URL_DATE), "return date in URL");
        Assert.assertFalse(results.cards(0).isEmpty(), "onward list has flights");
        Assert.assertFalse(results.cards(1).isEmpty(), "return list has flights");

        results.selectCard(0, 1).selectCard(1, 1);
        Assert.assertTrue(results.isCardSelected(0, 1), "onward flight selected");
        Assert.assertTrue(results.isCardSelected(1, 1), "return flight selected");
        Assert.assertTrue(results.isBookBarShown(), "combined Book bar (onward + return)");
        int expectedTotal = results.priceOf(results.cards(0).get(1)) + results.priceOf(results.cards(1).get(1));
        Assert.assertEquals(results.bookBarTotal(), expectedTotal, "combined total = onward + return fare");
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_E2E_03: 2 adults, 1 child, 1 infant, Business class")
    public void tcE2E03_passengersAndCabin() {
        FlightSearchPage page = bomToDel().selectOneWay().pickDepartureDate(departure()).openPassengerSelector();
        page.addPassenger(PassengerType.ADULTS)
            .addPassenger(PassengerType.CHILDREN)
            .addPassenger(PassengerType.INFANTS)
            .selectCabin("Business class");
        Assert.assertEquals(page.passengerCount(PassengerType.ADULTS), 2);
        Assert.assertEquals(page.passengerCount(PassengerType.CHILDREN), 1);
        Assert.assertEquals(page.passengerCount(PassengerType.INFANTS), 1);
        page.closePassengerSelector();
        Assert.assertTrue(page.passengerSummary().contains("Business"), "summary shows cabin: " + page.passengerSummary());
        page.clickSearch();

        FlightResultsPage results = new FlightResultsPage(driver).waitForResults();
        Assert.assertEquals(results.urlParam("adults"), "2");
        Assert.assertEquals(results.urlParam("childs"), "1");
        Assert.assertEquals(results.urlParam("infants"), "1");
        Assert.assertEquals(results.urlParam("class"), "Business");
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_E2E_04: change date from the results date strip")
    public void tcE2E04_changeDateFromStrip() {
        bomToDel().selectOneWay().pickDepartureDate(departure()).clickSearch();
        FlightResultsPage results = new FlightResultsPage(driver).waitForResults();
        if (!results.hasDateStrip()) {
            throw new SkipException("Cleartrip served a results layout without a date strip (A/B variant); "
                    + "nothing to test here");
        }

        LocalDate next = departure().plusDays(1);
        Assert.assertTrue(results.clickDate(next), "next day present in date strip: " + results.dateStripTexts());
        results.waitForResults();
        Assert.assertEquals(results.urlParam("depart_date"), next.format(URL_DATE), "URL date after strip click");

        LocalDate previous = departure();
        Assert.assertTrue(results.clickDate(previous), "original day still in strip: " + results.dateStripTexts());
        results.waitForResults();
        Assert.assertEquals(results.urlParam("depart_date"), previous.format(URL_DATE), "URL date after going back");
    }

    @Severity(SeverityLevel.NORMAL)
    @Test(description = "TC_E2E_05: airline + stops filter, sort by price, clear filters")
    public void tcE2E05_filtersAndSort() {
        bomToDel().selectOneWay().pickDepartureDate(departure()).clickSearch();
        FlightResultsPage results = new FlightResultsPage(driver).waitForResults();

        int before = results.shownCount();
        String airline = results.airlineOf(results.cards(0).get(0));
        results.applyAirlineFilter(airline).waitForResults();
        results.applyStopsFilter("Non Stop").waitForResults();

        Assert.assertTrue(results.shownCount() < before, "result count drops after filters");
        Assert.assertEquals(results.visibleAirlines(0), List.of(airline), "only the chosen airline is listed (chosen: " + airline + ")");

        results.sortByPrice().waitForResults();
        List<Integer> prices = results.visiblePrices(0);
        List<Integer> asc = new ArrayList<>(prices);
        Collections.sort(asc);
        List<Integer> desc = new ArrayList<>(asc);
        Collections.reverse(desc);
        Assert.assertTrue(prices.equals(asc) || prices.equals(desc), "prices are sorted: " + prices);

        results.clearAllFilters().waitForResults();
        Assert.assertTrue(results.shownCount() >= before - 1, "clear all restores the wider result set");
    }
}
