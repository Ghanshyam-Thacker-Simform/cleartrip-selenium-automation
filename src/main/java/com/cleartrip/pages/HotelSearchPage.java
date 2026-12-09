package com.cleartrip.pages;

import com.cleartrip.config.Config;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** https://www.cleartrip.com/hotels - the search form. */
public class HotelSearchPage extends BasePage {
    // The location box is the only text input on the page apart from the login modal's #mobile.
    private static final By LOCATION = By.cssSelector("input[type='text'][autocomplete='off']");
    // Check-in / check-out are the two "card-price" blocks showing e.g. "Wed, Dec 2".
    private static final By CHECK_IN = By.xpath("(//div[contains(@class,'card-price')])[1]");
    private static final By CHECK_OUT = By.xpath("(//div[contains(@class,'card-price')])[2]");
    private static final By GUESTS = By.xpath("//span[contains(normalize-space(),'Room') and contains(.,'Adult')]");
    private static final By DAY_ANY = By.cssSelector("div.DayPicker-Day");
    private static final By SEARCH_BTN = By.cssSelector(".home-page-submit-container button");
    private static final DateTimeFormatter DAY_LABEL = DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH);

    public HotelSearchPage(WebDriver driver) { super(driver); }

    @Step("Open the Cleartrip hotels search page")
    public HotelSearchPage open() {
        driver.get(Config.get("baseUrl") + "/hotels");
        visible(LOCATION);
        dismissPopups();
        return this;
    }

    @Step("Set location: type '{query}', pick '{suggestionText}'")
    public HotelSearchPage setLocation(String query, String suggestionText) {
        type(LOCATION, query);
        click(By.xpath("//*[normalize-space(text())='" + suggestionText + "']"));
        return this;
    }

    public String locationValue() { return visible(LOCATION).getAttribute("value"); }

    @Step("Pick check-in date {date}")
    public HotelSearchPage pickCheckIn(LocalDate date) {
        if (!isPresent(DAY_ANY, 1)) click(CHECK_IN); // calendar may already be open
        click(dayCell(date));
        return this;
    }

    /** After check-in is picked the check-out calendar normally opens by itself. */
    @Step("Pick check-out date {date}")
    public HotelSearchPage pickCheckOut(LocalDate date) {
        if (!isPresent(DAY_ANY, 2)) click(CHECK_OUT);
        click(dayCell(date));
        return this;
    }

    @Step("Open the check-in calendar")
    public void openCheckInCalendar() { click(CHECK_IN); }

    @Step("Check whether {date} can be selected")
    public boolean isDaySelectable(LocalDate date) {
        visible(DAY_ANY);
        var cells = all(dayCell(date));
        return !cells.isEmpty() && !"true".equals(cells.get(0).getAttribute("aria-disabled"));
    }

    /** Picks one of the "Quick select" options, e.g. "2 Rooms, 4 Adults". */
    @Step("Choose rooms & guests: {quickOption}")
    public HotelSearchPage chooseGuests(String quickOption) {
        click(GUESTS);
        click(By.xpath("//li[contains(@class,'dropdown-new__item')][normalize-space()='" + quickOption + "']"));
        return this;
    }

    public String guestsSummary() { return text(GUESTS); }

    @Step("Click Search hotels")
    public void clickSearch() { click(SEARCH_BTN); }

    public boolean isOnSearchPage() { return !currentUrl().contains("/hotels/results"); }

    private static By dayCell(LocalDate date) {
        return By.cssSelector("div.DayPicker-Day[aria-label='" + DAY_LABEL.format(date) + "']");
    }
}
