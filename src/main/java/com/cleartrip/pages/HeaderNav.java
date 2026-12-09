package com.cleartrip.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Module switcher (top tabs on flights/hotels, left sidebar on buses). */
public class HeaderNav extends BasePage {
    public HeaderNav(WebDriver driver) { super(driver); }

    private static By link(String label) {
        return By.xpath("//a[.//*[normalize-space(text())='" + label + "'] or normalize-space(text())='" + label + "']");
    }

    @Step("Open Flights from the navigation")
    public void openFlights() { click(link("Flights")); waitForUrlContains("/flights"); }

    @Step("Open Hotels from the navigation")
    public void openHotels() { click(link("Hotels")); waitForUrlContains("/hotels"); dismissPopups(); }

    /** The tab is called "Buses" on flights/hotels pages and "Bus" in the buses sidebar. */
    @Step("Open Buses from the navigation")
    public void openBuses() {
        By buses = isPresent(link("Buses"), 2) ? link("Buses") : link("Bus");
        click(buses);
        waitForUrlContains("/bus");
    }
}
