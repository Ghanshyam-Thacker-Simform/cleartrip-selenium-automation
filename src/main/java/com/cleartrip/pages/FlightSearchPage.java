package com.cleartrip.pages;

import com.cleartrip.config.Config;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** https://www.cleartrip.com/flights - the search form. */
public class FlightSearchPage extends BasePage {
    // Trip type: the real <input type=radio> is covered by a styled div, so click its <label for=...>
    private static final By ONE_WAY = By.cssSelector("label[for='oneway']");
    private static final By ROUND_TRIP = By.cssSelector("label[for='roundtrip']");
    private static final By FROM = By.cssSelector("input[placeholder='Where from?']");
    private static final By TO = By.cssSelector("input[placeholder='Where to?']");
    // Swap arrows have no id/testid: they are the only absolutely positioned box between the two fields.
    private static final By SWAP = By.xpath("//input[@placeholder='Where from?']/following::div[contains(@class,'p-absolute')][1]");
    private static final By DEPART_DATE = By.cssSelector("[data-testid='dateSelectOnward']");
    private static final By RETURN_DATE = By.cssSelector("[data-testid='dateSelectReturn']");
    private static final By DAY_ANY = By.cssSelector("div.DayPicker-Day");
    // The CTA is labelled "Search Flights" once a destination is set and "Explore" while it is empty.
    private static final By SEARCH_BTN = By.xpath("//button[.//h4[normalize-space()='Search Flights' or normalize-space()='Explore']]");
    private static final By PAX_SUMMARY = By.cssSelector("[data-testid='paxClassContainerId']");
    private static final By SAME_CITY_ERROR = By.xpath("//*[contains(normalize-space(text()),'cannot be same')]");
    private static final By PAGE_TITLE = By.tagName("h1");
    private static final DateTimeFormatter DAY_LABEL = DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH);

    public FlightSearchPage(WebDriver driver) { super(driver); }

    @Step("Open the Cleartrip flights search page")
    public FlightSearchPage open() {
        driver.get(Config.get("baseUrl") + "/flights");
        visible(FROM);
        dismissPopups();
        return this;
    }

    @Step("Select One way")
    public FlightSearchPage selectOneWay() { click(ONE_WAY); return this; }

    @Step("Select Round trip")
    public FlightSearchPage selectRoundTrip() { click(ROUND_TRIP); return this; }

    /** Types in the From box and clicks the suggestion that contains the IATA code, e.g. "(BOM)". */
    @Step("Set From: type '{query}', pick ({airportCode})")
    public FlightSearchPage setFrom(String query, String airportCode) {
        type(FROM, query);
        click(suggestion(airportCode));
        return this;
    }

    @Step("Set To: type '{query}', pick ({airportCode})")
    public FlightSearchPage setTo(String query, String airportCode) {
        type(TO, query);
        click(suggestion(airportCode));
        return this;
    }

    public String fromValue() { return visible(FROM).getAttribute("value"); }

    public String toValue() { return visible(TO).getAttribute("value"); }

    @Step("Click the swap arrows between From and To")
    public FlightSearchPage swapAirports() { click(SWAP); return this; }

    /** Types text into From and reports whether any airport suggestion was offered. */
    @Step("Type '{query}' in From and look for airport suggestions")
    public boolean suggestionsOfferedFor(String query) {
        type(FROM, query);
        return isPresent(By.xpath("//li[.//p[contains(., '(')]]"), 3);
    }

    // ---- dates -------------------------------------------------------------------------------
    @Step("Pick departure date {date}")
    public FlightSearchPage pickDepartureDate(LocalDate date) {
        click(DEPART_DATE);
        click(dayCell(date));
        return this;
    }

    @Step("Pick return date {date}")
    public FlightSearchPage pickReturnDate(LocalDate date) {
        openReturnCalendar();
        click(dayCell(date));
        return this;
    }

    @Step("Open the departure calendar")
    public void openDepartureCalendar() { click(DEPART_DATE); }

    /** After choosing a departure date the return calendar usually opens itself; only click if it did not. */
    @Step("Open the return calendar")
    public void openReturnCalendar() {
        if (!isPresent(DAY_ANY, 2)) click(RETURN_DATE);
    }

    /**
     * True if the day can be picked in the open calendar. Days not rendered at all (return calendar hides
     * dates before departure) or marked aria-disabled count as not selectable.
     */
    @Step("Check whether {date} can be selected")
    public boolean isDaySelectable(LocalDate date) {
        visible(DAY_ANY); // calendar is open
        var cells = all(dayCell(date));
        return !cells.isEmpty() && !"true".equals(cells.get(0).getAttribute("aria-disabled"));
    }

    // ---- passengers & cabin ---------------------------------------------------------------------
    @Step("Open the travellers & class selector")
    public FlightSearchPage openPassengerSelector() { click(PAX_SUMMARY); return this; }

    public String passengerSummary() { return text(PAX_SUMMARY); }

    @Step("Add one {type}")
    public FlightSearchPage addPassenger(PassengerType type) { click(stepper(type, 2)); return this; }

    @Step("Remove one {type}")
    public FlightSearchPage removePassenger(PassengerType type) { click(stepper(type, 1)); return this; }

    public int passengerCount(PassengerType type) {
        return Integer.parseInt(text(By.xpath(row(type) + "//p[contains(@class,'mx-4')]")));
    }

    public boolean canAddPassenger(PassengerType type) {
        return visible(stepper(type, 2)).isEnabled();
    }

    public boolean canRemovePassenger(PassengerType type) {
        return visible(stepper(type, 1)).isEnabled();
    }

    @Step("Choose cabin class {cabin}")
    public FlightSearchPage selectCabin(String cabin) {
        click(By.xpath("//p[normalize-space()='" + cabin + "']"));
        return this;
    }

    /** Closes the passenger drop-down by clicking the page heading. */
    @Step("Close the travellers & class selector")
    public FlightSearchPage closePassengerSelector() { click(PAGE_TITLE); return this; }

    // ---- search ------------------------------------------------------------------------------------
    @Step("Click Search Flights")
    public void clickSearch() { click(SEARCH_BTN); }

    public String searchButtonLabel() { return text(SEARCH_BTN); }

    @Step("Look for the 'cannot be same' error")
    public boolean isSameCityErrorShown() { return isPresent(SAME_CITY_ERROR, 5); }

    public boolean isOnSearchPage() { return currentUrl().contains("/flights") && !currentUrl().contains("/results"); }

    public boolean isOnExplorePage() { return currentUrl().contains("/flights/explore"); }

    public enum PassengerType {
        ADULTS("Adults"), CHILDREN("Children"), INFANTS("Infants");
        final String label;
        PassengerType(String label) { this.label = label; }
    }

    // ---- locator builders -------------------------------------------------------------------------
    private static By suggestion(String airportCode) {
        return By.xpath("//li[.//p[contains(., '(" + airportCode + ")')]]");
    }

    private static By dayCell(LocalDate date) {
        return By.cssSelector("div.DayPicker-Day[aria-label='" + DAY_LABEL.format(date) + "']");
    }

    /** One row of the passenger drop-down, found by its label (Adults / Children / Infants). */
    private static String row(PassengerType t) {
        return "//div[contains(@class,'dropdown__item')][.//p[normalize-space()='" + t.label + "']]";
    }

    /** Each row has two buttons: [1] minus, [2] plus. */
    private static By stepper(PassengerType t, int index) {
        return By.xpath("(" + row(t) + "//button)[" + index + "]");
    }
}
