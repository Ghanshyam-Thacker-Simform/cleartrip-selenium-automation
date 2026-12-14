package com.cleartrip.pageObjectModel.flightPages;

import com.cleartrip.pageObjectModel.basePage.*;
import com.cleartrip.testHelpers.*;
import io.qameta.allure.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import java.time.*;
import java.util.*;

public class FlightResultsPage extends BasePage {
    private static final By CARD = By.cssSelector("[data-testid='flight-card']");
    private static final By SHOWN_COUNT = By.xpath("//p[starts-with(normalize-space(),'of ') and contains(.,'flights')]/preceding-sibling::h3");
    private static final By CLEAR_ALL = By.xpath("//p[normalize-space()='Clear all filters']");
    private static final By BOOK_BAR_BUTTON = By.xpath("//button[.//h4[normalize-space()='Book now' or normalize-space()='Book']"
            + " or normalize-space()='Book now']");
    private static final By FARE_MODAL_CONTINUE = By.xpath("//button[normalize-space()='Continue' or .//h4[normalize-space()='Continue']]");
    private static final By PRICE = By.xpath(".//*[starts-with(normalize-space(text()),'₹') and not(contains(.,'off'))]");
    // airline name sits next to the logo, as a <p> in one results layout and an <h4> in another
    private static final By AIRLINE_NAME = By.xpath("(.//img[@alt]/ancestor::div[following-sibling::div//*[self::h4 or self::p]][1]"
            + "/following-sibling::div//*[self::h4 or self::p])[1]");
    private static final By FORM_DEPART_DATE = By.cssSelector("input[name='from']");
    private static final By FORM_SEARCH = By.xpath("//button[.//h4/p[normalize-space()='Search']]");
    private static final String DATE_STRIP_SCRIPT = "return [...document.querySelectorAll('p,h4')]"
            + ".map(e => e.textContent.trim())"
            + ".filter(t => /^(Mon|Tue|Wed|Thu|Fri|Sat|Sun), \\d{2} [A-Za-z]{3}$/.test(t));";

    public FlightResultsPage(WebDriver driver) {
        super(driver);
    }

    @Step("Wait for flight results")
    public FlightResultsPage waitForResults() {
        waitForUrlContains("/flights/results");
        visible(CARD);
        return this;
    }

    public List<WebElement> cards(int leg) {
        return all(By.cssSelector("[data-testid='flight-card'][data-leg='" + leg + "']"));
    }

    public int shownCount() {
        return PriceHelper.parse(text(SHOWN_COUNT));
    }

    public String airlineOf(WebElement card) {
        return card.findElement(AIRLINE_NAME).getText().trim();
    }

    public int priceOf(WebElement card) {
        return PriceHelper.parse(card.findElement(PRICE).getText());
    }

    public List<String> visibleAirlines(int leg) {
        return cards(leg).stream().map(this::airlineOf).distinct().toList();
    }

    public List<Integer> visiblePrices(int leg) {
        return cards(leg).stream().map(this::priceOf).toList();
    }

    @Step("Select flight #{index} in leg {leg}")
    public FlightResultsPage selectCard(int leg, int index) {
        wait.until(d -> {
            List<WebElement> cards = cards(leg);
            if (cards.size() <= index) return false;
            scrollIntoView(cards.get(index));
            cards.get(index).click();
            return true;
        });
        return this;
    }

    public boolean isCardSelected(int leg, int index) {
        return "true".equals(cards(leg).get(index).getAttribute("data-selected"));
    }

    @Step("Filter stops: {label}")
    public FlightResultsPage applyStopsFilter(String label) {
        click(By.xpath("//p[normalize-space()='" + label + "']"));
        return this;
    }

    @Step("Filter airline: {airline}")
    public FlightResultsPage applyAirlineFilter(String airline) {
        click(By.xpath("//div[contains(@class,'checkbox-hover-border')][.//p[normalize-space()='" + airline + "']]"));
        return this;
    }

    @Step("Sort by price")
    public FlightResultsPage sortByPrice() {
        click(By.xpath("//p[normalize-space()='Price']"));
        return this;
    }

    @Step("Clear all filters")
    public FlightResultsPage clearAllFilters() {
        click(CLEAR_ALL);
        return this;
    }

    @SuppressWarnings("unchecked")
    public List<String> dateStripTexts() {
        return (List<String>) runScript(DATE_STRIP_SCRIPT);
    }

    // some results layouts have no date strip at all
    @Step("Check for a date strip")
    public boolean hasDateStrip() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> !dateStripTexts().isEmpty());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    @Step("Click {date} in the date strip")
    public boolean clickDate(LocalDate date) {
        try {
            click(By.xpath("//*[self::p or self::h4][normalize-space()='" + DateHelper.DATE_TAB.format(date) + "']"));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    // layouts without a date strip keep a compact search form at the top: change the date there and search again
    @Step("Change the date to {date} in the search form")
    public boolean changeDateFromSearchForm(LocalDate date) {
        try {
            click(FORM_DEPART_DATE);
            click(By.cssSelector("div.DayPicker-Day[aria-label='" + DateHelper.CALENDAR_DAY.format(date) + "']"));
            if (isPresent(FORM_SEARCH, 3)) click(FORM_SEARCH); // the page may already have searched on its own
            String expected = DateHelper.URL_DATE.format(date);
            wait.until(d -> expected.equals(urlParam("depart_date")));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    @Step("Click Book on the first flight")
    public void bookFirstFlight() {
        visible(CARD).findElement(By.xpath(".//button[.//h4[normalize-space()='Book']]")).click();
    }

    @Step("Look for the combined Book bar")
    public boolean isBookBarShown() {
        try {
            scrollIntoView(wait.until(ExpectedConditions.presenceOfElementLocated(BOOK_BAR_BUTTON)));
            return isPresent(BOOK_BAR_BUTTON, 5);
        } catch (TimeoutException e) {
            return false;
        }
    }

    public int bookBarTotal() {
        WebElement bar = driver.findElement(BOOK_BAR_BUTTON)
                .findElement(By.xpath("./ancestor::div[.//p[contains(.,'₹')] or .//*[contains(text(),'₹')]][1]"));
        return PriceHelper.parse(bar.findElement(PRICE).getText());
    }

    public boolean isFareModalDisplayed() {
        return isPresent(FARE_MODAL_CONTINUE, 10);
    }
}
