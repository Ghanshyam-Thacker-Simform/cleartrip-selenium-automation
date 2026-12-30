package com.cleartrip.pageObjectModel.hotelPages;

import com.cleartrip.pageObjectModel.basePage.*;
import com.cleartrip.sharedUtilities.*;
import com.cleartrip.testHelpers.*;
import io.qameta.allure.*;
import org.openqa.selenium.*;
import java.time.*;
import java.util.*;

public class HotelSearchPage extends BasePage {
    private static final By LOCATION = By.cssSelector("input[type='text'][autocomplete='off']");
    private static final By CHECK_IN = By.xpath("(//div[contains(@class,'card-price')])[1]");
    private static final By CHECK_OUT = By.xpath("(//div[contains(@class,'card-price')])[2]");
    private static final By GUESTS = By.xpath("//span[contains(normalize-space(),'Room') and contains(.,'Adult')]");
    private static final By ANY_DAY = By.cssSelector("div.DayPicker-Day");
    private static final By SEARCH_BUTTON = By.cssSelector(".home-page-submit-container button");

    public HotelSearchPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open the hotels search page")
    public HotelSearchPage open() {
        driver.get(Config.get("baseUrl") + "/hotels");
        visible(LOCATION);
        dismissPopups();
        return this;
    }

    @Step("Set location: type '{query}', pick '{option}'")
    public HotelSearchPage setLocation(String query, String option) {
        type(LOCATION, query);
        click(By.xpath("//*[normalize-space(text())='" + option + "']"));
        return this;
    }

    @Step("Pick check-in date {date}")
    public HotelSearchPage pickCheckIn(LocalDate date) {
        if (!isPresent(ANY_DAY, 1)) click(CHECK_IN);
        click(dayCell(date));
        return this;
    }

    @Step("Pick check-out date {date}")
    public HotelSearchPage pickCheckOut(LocalDate date) {
        if (!isPresent(ANY_DAY, 2)) click(CHECK_OUT);
        click(dayCell(date));
        return this;
    }

    @Step("Open the check-in calendar")
    public void openCheckInCalendar() {
        click(CHECK_IN);
    }

    @Step("Check whether {date} can be selected")
    public boolean isDaySelectable(LocalDate date) {
        visible(ANY_DAY);
        List<WebElement> cells = all(dayCell(date));
        return !cells.isEmpty() && !"true".equals(cells.get(0).getAttribute("aria-disabled"));
    }

    @Step("Choose rooms and guests: {option}")
    public HotelSearchPage chooseGuests(String option) {
        click(GUESTS);
        click(By.xpath("//li[contains(@class,'dropdown-new__item')][normalize-space()='" + option + "']"));
        return this;
    }

    public String guestsSummary() {
        return text(GUESTS);
    }

    @Step("Click Search hotels")
    public void clickSearch() {
        click(SEARCH_BUTTON);
    }

    public boolean isFormShown() {
        return isPresent(LOCATION, 10);
    }

    public boolean isOnSearchPage() {
        return !currentUrl().contains("/hotels/results");
    }

    private static By dayCell(LocalDate date) {
        return By.cssSelector("div.DayPicker-Day[aria-label='" + DateHelper.CALENDAR_DAY.format(date) + "']");
    }
}
