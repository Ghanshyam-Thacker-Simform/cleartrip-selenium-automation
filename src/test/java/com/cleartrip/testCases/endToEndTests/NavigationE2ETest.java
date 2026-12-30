package com.cleartrip.testCases.endToEndTests;

import com.cleartrip.pageObjectModel.busPages.*;
import com.cleartrip.pageObjectModel.commonPages.*;
import com.cleartrip.pageObjectModel.flightPages.*;
import com.cleartrip.pageObjectModel.hotelPages.*;
import com.cleartrip.testFixtures.*;
import io.qameta.allure.*;
import org.testng.annotations.*;

import static org.testng.Assert.*;

@Feature("Cross-module navigation")
@Story("End-to-end journeys")
public class NavigationE2ETest extends BaseTest {

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "TC_E2E_10: open Flights, Hotels and Buses from the menu as a guest")
    public void tcE2E10_navigateAcrossModules() {
        HeaderNav nav = new HeaderNav(driver);
        new FlightSearchPage(driver).open();

        nav.openHotels();
        assertTrue(new HotelSearchPage(driver).isFormShown(), "hotel search form should be shown");

        nav.openBuses();
        assertTrue(new BusSearchPage(driver).isFormShown(), "bus search form should be shown");

        nav.openFlights();
        assertTrue(new FlightSearchPage(driver).isFormShown(), "flight search form should be shown");
    }
}
