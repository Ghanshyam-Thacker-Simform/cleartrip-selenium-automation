package com.cleartrip.testCases.endToEndTests;

import com.cleartrip.pageObjectModel.busPages.*;
import com.cleartrip.pageObjectModel.commonPages.*;
import com.cleartrip.pageObjectModel.flightPages.*;
import com.cleartrip.pageObjectModel.hotelPages.*;
import com.cleartrip.sharedUtilities.*;
import com.cleartrip.testData.TestData.*;
import com.cleartrip.testFixtures.*;
import io.qameta.allure.*;
import org.testng.annotations.*;

import static com.cleartrip.testHelpers.DateHelper.*;
import static org.testng.Assert.*;

@Feature("Cross-module navigation")
@Story("End-to-end journeys")
public class NavigationE2ETest extends BaseTest {

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "TC_E2E_10: Flights -> Hotels -> Buses -> Flights as a guest")
    public void tcE2E10_navigateAcrossModules() {
        FlightData flight = testData.flight();
        HotelData hotel = testData.hotel();
        BusData bus = testData.bus();
        String baseUrl = Config.get("baseUrl");
        HeaderNav nav = new HeaderNav(driver);

        new FlightSearchPage(driver).open().selectOneWay()
                .setFrom(flight.fromQuery(), flight.fromCode())
                .setTo(flight.toQuery(), flight.toCode())
                .pickDepartureDate(daysFromToday(flight.departureDaysFromToday()))
                .clickSearch();
        new FlightResultsPage(driver).waitForResults();

        driver.get(baseUrl + "/flights");
        nav.openHotels();
        new HotelSearchPage(driver).setLocation(hotel.locationQuery(), hotel.locationOption()).clickSearch();
        new HotelResultsPage(driver).waitForResults();

        driver.get(baseUrl + "/hotels");
        nav.openHotels();
        nav.openBuses();
        new BusSearchPage(driver).setFrom(bus.from()).setTo(bus.to()).clickSearch();
        new BusResultsPage(driver).waitForResults();

        driver.get(baseUrl + "/bus");
        nav.openFlights();
        assertTrue(new FlightSearchPage(driver).isOnSearchPage(), "flights search form should be open again");
    }
}
