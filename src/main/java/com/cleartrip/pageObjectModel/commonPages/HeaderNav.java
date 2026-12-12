package com.cleartrip.pageObjectModel.commonPages;

import com.cleartrip.pageObjectModel.basePage.*;
import io.qameta.allure.*;
import org.openqa.selenium.*;

public class HeaderNav extends BasePage {
    public HeaderNav(WebDriver driver) {
        super(driver);
    }

    @Step("Open Flights from the navigation")
    public void openFlights() {
        click(link("Flights"));
        waitForUrlContains("/flights");
    }

    @Step("Open Hotels from the navigation")
    public void openHotels() {
        click(link("Hotels"));
        waitForUrlContains("/hotels");
        dismissPopups();
    }

    // the tab reads "Buses" on flights/hotels pages and "Bus" in the bus sidebar
    @Step("Open Buses from the navigation")
    public void openBuses() {
        click(isPresent(link("Buses"), 2) ? link("Buses") : link("Bus"));
        waitForUrlContains("/bus");
    }

    private static By link(String label) {
        return By.xpath("//a[.//*[normalize-space(text())='" + label + "'] or normalize-space(text())='" + label + "']");
    }
}
