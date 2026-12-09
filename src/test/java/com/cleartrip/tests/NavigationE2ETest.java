package com.cleartrip.tests;

import com.cleartrip.base.BaseTest;
import com.cleartrip.pages.*;
import com.cleartrip.utils.DateUtils;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Cleartrip web")
@Feature("Cross-module navigation")
@Story("End-to-end journeys")
public class NavigationE2ETest extends BaseTest {

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "TC_E2E_10: Flights -> Hotels -> Buses -> Flights as a guest")
    public void tcE2E10_navigateAcrossModules() {
        // Flights
        new FlightSearchPage(driver).open().selectOneWay()
                .setFrom("Mumbai", "BOM").setTo("Delhi", "DEL")
                .pickDepartureDate(DateUtils.daysFromToday(30)).clickSearch();
        new FlightResultsPage(driver).waitForResults();

        // Hotels
        driver.get(com.cleartrip.config.Config.get("baseUrl") + "/flights");
        HeaderNav nav = new HeaderNav(driver);
        nav.openHotels();
        new HotelSearchPage(driver).setLocation("Goa", "Panaji").clickSearch();
        new HotelResultsPage(driver).waitForResults();

        // Buses
        driver.get(com.cleartrip.config.Config.get("baseUrl") + "/hotels");
        nav.openHotels();
        nav.openBuses();
        BusSearchPage bus = new BusSearchPage(driver);
        bus.setFrom("Mumbai").setTo("Pune").clickSearch();
        new BusResultsPage(driver).waitForResults();

        // Back to Flights
        driver.get(com.cleartrip.config.Config.get("baseUrl") + "/bus");
        nav.openFlights();
        Assert.assertTrue(new FlightSearchPage(driver).isOnSearchPage(), "flights form is usable again");
        Assert.assertFalse(driver.getCurrentUrl().contains("login"), "never forced to a login page");
    }
}
