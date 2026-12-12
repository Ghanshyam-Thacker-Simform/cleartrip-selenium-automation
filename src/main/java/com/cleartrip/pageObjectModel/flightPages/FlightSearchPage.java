package com.cleartrip.pageObjectModel.flightPages;

import com.cleartrip.pageObjectModel.basePage.*;
import com.cleartrip.sharedUtilities.*;
import com.cleartrip.testHelpers.*;
import io.qameta.allure.*;
import org.openqa.selenium.*;
import java.time.*;
import java.util.*;

public class FlightSearchPage extends BasePage {
    private static final By ONE_WAY = By.cssSelector("label[for='oneway']");
    private static final By ROUND_TRIP = By.cssSelector("label[for='roundtrip']");
    private static final By FROM = By.cssSelector("input[placeholder='Where from?']");
    private static final By TO = By.cssSelector("input[placeholder='Where to?']");
    private static final By SWAP = By.xpath("//input[@placeholder='Where from?']/following::div[contains(@class,'p-absolute')][1]");
    private static final By DEPART_DATE = By.cssSelector("[data-testid='dateSelectOnward']");
    private static final By RETURN_DATE = By.cssSelector("[data-testid='dateSelectReturn']");
    private static final By ANY_DAY = By.cssSelector("div.DayPicker-Day");
    private static final By ANY_SUGGESTION = By.xpath("//li[.//p[contains(., '(')]]");
    private static final By SEARCH_BUTTON = By.xpath("//button[.//h4[normalize-space()='Search Flights' or normalize-space()='Explore']]");
    private static final By PASSENGER_SUMMARY = By.cssSelector("[data-testid='paxClassContainerId']");
    private static final By SAME_CITY_ERROR = By.xpath("//*[contains(normalize-space(text()),'cannot be same')]");
    private static final By PAGE_TITLE = By.tagName("h1");

    public enum PassengerType {
        ADULTS("Adults"), CHILDREN("Children"), INFANTS("Infants");

        private final String label;

        PassengerType(String label) {
            this.label = label;
        }
    }

    public FlightSearchPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open the flights search page")
    public FlightSearchPage open() {
        driver.get(Config.get("baseUrl") + "/flights");
        visible(FROM);
        dismissPopups();
        return this;
    }

    @Step("Select One way")
    public FlightSearchPage selectOneWay() {
        click(ONE_WAY);
        return this;
    }

    @Step("Select Round trip")
    public FlightSearchPage selectRoundTrip() {
        click(ROUND_TRIP);
        return this;
    }

    @Step("Set From: {query} ({airportCode})")
    public FlightSearchPage setFrom(String query, String airportCode) {
        type(FROM, query);
        click(suggestion(airportCode));
        return this;
    }

    @Step("Set To: {query} ({airportCode})")
    public FlightSearchPage setTo(String query, String airportCode) {
        type(TO, query);
        click(suggestion(airportCode));
        return this;
    }

    public String fromValue() {
        return visible(FROM).getAttribute("value");
    }

    public String toValue() {
        return visible(TO).getAttribute("value");
    }

    @Step("Swap From and To")
    public FlightSearchPage swapAirports() {
        click(SWAP);
        return this;
    }

    @Step("Type '{query}' in From and look for suggestions")
    public boolean suggestionsOfferedFor(String query) {
        type(FROM, query);
        return isPresent(ANY_SUGGESTION, 3);
    }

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
    public void openDepartureCalendar() {
        click(DEPART_DATE);
    }

    @Step("Open the return calendar")
    public void openReturnCalendar() {
        if (!isPresent(ANY_DAY, 2)) click(RETURN_DATE);
    }

    @Step("Check whether {date} can be selected")
    public boolean isDaySelectable(LocalDate date) {
        visible(ANY_DAY);
        List<WebElement> cells = all(dayCell(date));
        return !cells.isEmpty() && !"true".equals(cells.get(0).getAttribute("aria-disabled"));
    }

    @Step("Open the travellers and class selector")
    public FlightSearchPage openPassengerSelector() {
        click(PASSENGER_SUMMARY);
        return this;
    }

    public String passengerSummary() {
        return text(PASSENGER_SUMMARY);
    }

    @Step("Add one {type}")
    public FlightSearchPage addPassenger(PassengerType type) {
        click(plusButton(type));
        return this;
    }

    public int passengerCount(PassengerType type) {
        return Integer.parseInt(text(By.xpath(passengerRow(type) + "//p[contains(@class,'mx-4')]")));
    }

    public boolean canAddPassenger(PassengerType type) {
        return visible(plusButton(type)).isEnabled();
    }

    public boolean canRemovePassenger(PassengerType type) {
        return visible(minusButton(type)).isEnabled();
    }

    @Step("Choose cabin class {cabin}")
    public FlightSearchPage selectCabin(String cabin) {
        click(By.xpath("//p[normalize-space()='" + cabin + "']"));
        return this;
    }

    @Step("Close the travellers and class selector")
    public FlightSearchPage closePassengerSelector() {
        click(PAGE_TITLE);
        return this;
    }

    @Step("Click Search Flights")
    public void clickSearch() {
        click(SEARCH_BUTTON);
    }

    public String searchButtonLabel() {
        return text(SEARCH_BUTTON);
    }

    public boolean isSameCityErrorShown() {
        return isPresent(SAME_CITY_ERROR, 5);
    }

    public boolean isOnSearchPage() {
        return currentUrl().contains("/flights") && !currentUrl().contains("/results");
    }

    public boolean isOnExplorePage() {
        return currentUrl().contains("/flights/explore");
    }

    private static By suggestion(String airportCode) {
        return By.xpath("//li[.//p[contains(., '(" + airportCode + ")')]]");
    }

    private static By dayCell(LocalDate date) {
        return By.cssSelector("div.DayPicker-Day[aria-label='" + DateHelper.CALENDAR_DAY.format(date) + "']");
    }

    private static String passengerRow(PassengerType type) {
        return "//div[contains(@class,'dropdown__item')][.//p[normalize-space()='" + type.label + "']]";
    }

    private static By minusButton(PassengerType type) {
        return By.xpath("(" + passengerRow(type) + "//button)[1]");
    }

    private static By plusButton(PassengerType type) {
        return By.xpath("(" + passengerRow(type) + "//button)[2]");
    }
}
