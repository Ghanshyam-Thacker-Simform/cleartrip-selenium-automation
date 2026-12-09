package com.cleartrip.pages;

import com.cleartrip.utils.PriceUtils;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** https://www.cleartrip.com/flights/results */
public class FlightResultsPage extends BasePage {
    // Cards carry data-leg (0 = onward, 1 = return), data-card-index and data-selected.
    private static final String CARD_CSS = "[data-testid='flight-card']";
    private static final By CARD = By.cssSelector(CARD_CSS);
    // Header "65 of 224 flights": <h3>65</h3><p>of 224 flights</p>
    private static final By SHOWN_COUNT = By.xpath("//p[starts-with(normalize-space(),'of ') and contains(.,'flights')]/preceding-sibling::h3");
    private static final By CLEAR_ALL = By.xpath("//p[normalize-space()='Clear all filters']");
    // Round-trip bar button: "Book now" in one results layout, "Book" in another. Round-trip cards have no Book button.
    private static final By BOOK_BAR_BUTTON = By.xpath("//button[.//h4[normalize-space()='Book now' or normalize-space()='Book']"
            + " or normalize-space()='Book now']");
    private static final By FARE_MODAL_CONTINUE = By.xpath("//button[normalize-space()='Continue' or .//h4[normalize-space()='Continue']]");
    private static final DateTimeFormatter DATE_CARD_TEXT = DateTimeFormatter.ofPattern("EEE, dd MMM", Locale.ENGLISH);

    public FlightResultsPage(WebDriver driver) { super(driver); }

    @Step("Wait for flight results to load")
    public FlightResultsPage waitForResults() {
        wait.until(ExpectedConditions.urlContains("/flights/results"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(CARD));
        return this;
    }

    // ---- cards -----------------------------------------------------------------------------------------
    public List<WebElement> cards(int leg) {
        return all(By.cssSelector(CARD_CSS + "[data-leg='" + leg + "']"));
    }

    public int visibleFlightCount() { return all(CARD).size(); }

    /** Number from the "65 of 224 flights" header (cards are virtualised, so DOM count is not the total). */
    public int shownCount() { return Integer.parseInt(text(SHOWN_COUNT).replaceAll("[^0-9]", "")); }

    public String airlineOf(WebElement card) {
        // Anchored on the airline logo (<img alt="QP">): its sibling block holds <p>Airline</p><p>QP-1117</p>.
        // Using the first p.t-truncate would pick up the "departs from nearby airport" banner on some cards.
        // Layouts differ in nesting and in the tag: <p>Airline</p> in one, <h4>Airline</h4> in another. So take the
        // nearest ancestor of the logo that has a text block next to it, and read that block's first h4/p.
        return card.findElement(By.xpath("(.//img[@alt]/ancestor::div[following-sibling::div//*[self::h4 or self::p]][1]"
                + "/following-sibling::div//*[self::h4 or self::p])[1]")).getText().trim();
    }

    public int priceOf(WebElement card) {
        // The fare is the first rupee amount that is not a discount line ("... off with CODE").
        return PriceUtils.parse(card.findElement(
                By.xpath("(.//*[starts-with(normalize-space(text()),'₹') and not(contains(.,'off'))])[1]")).getText());
    }

    public List<String> visibleAirlines(int leg) {
        return cards(leg).stream().map(this::airlineOf).distinct().collect(Collectors.toList());
    }

    public List<Integer> visiblePrices(int leg) {
        return cards(leg).stream().map(this::priceOf).collect(Collectors.toList());
    }

    @Step("Select flight card #{index} in leg {leg} (0 = onward, 1 = return)")
    public FlightResultsPage selectCard(int leg, int index) {
        // The list is virtualised and fills in after the page loads: wait until this card is in the DOM.
        wait.until(d -> cards(leg).size() > index);
        for (int attempt = 1; ; attempt++) {
            try {
                WebElement card = cards(leg).get(index);
                scrollIntoView(card);
                card.click();
                return this;
            } catch (StaleElementReferenceException | IndexOutOfBoundsException e) {
                if (attempt == 3) throw e;   // the list re-rendered under us: look the card up again
            }
        }
    }

    public boolean isCardSelected(int leg, int index) {
        return "true".equals(cards(leg).get(index).getAttribute("data-selected"));
    }

    // ---- filters & sorting -------------------------------------------------------------------------------
    /** Stops tiles ("Non Stop", "1 Stop") are plain text blocks inside the STOPS filter. */
    @Step("Filter stops: {label}")
    public FlightResultsPage applyStopsFilter(String label) {
        click(By.xpath("//p[normalize-space()='" + label + "']"));
        return this;
    }

    /** Airline rows are checkbox blocks (class checkbox-hover-border) identified by the airline name. */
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
    public FlightResultsPage clearAllFilters() { click(CLEAR_ALL); return this; }

    // ---- date strip ----------------------------------------------------------------------------------------
    // Cleartrip A/B-tests the results layout: one variant tags the strip cells data-testid='dateCard' (label in a
    // <p>), another has no test ids (label in an <h4>). The "Wed, 13 Jan" label is the only thing common to both.

    /** Labels such as "Wed, 13 Jan" currently shown in the date strip (diagnostics for assertion messages). */
    @SuppressWarnings("unchecked")
    public List<String> dateStripTexts() {
        return (List<String>) ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "return [...document.querySelectorAll('p,h4')].map(e => e.textContent.trim())"
                + ".filter(t => /^(Mon|Tue|Wed|Thu|Fri|Sat|Sun), \\d{2} [A-Za-z]{3}$/.test(t));");
    }

    /**
     * A third layout (seen on GitHub-hosted runners) is a plain table with no date strip at all. Waits briefly
     * for any "Wed, 13 Jan" label to appear.
     */
    @Step("Check that this results layout has a date strip")
    public boolean hasDateStrip() {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(10))
                    .until(d -> !dateStripTexts().isEmpty());
            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    /**
     * Clicks the date cell labelled like "Wed, 13 Jan"; false if it is not in the strip. The strip re-renders
     * (briefly empty) after every click, so poll and retry on stale/intercepted elements.
     */
    @Step("Click {date} in the date strip")
    public boolean clickDate(LocalDate date) {
        By cell = By.xpath("//*[self::p or self::h4][normalize-space()='" + DATE_CARD_TEXT.format(date) + "']");
        try {
            wait.until(d -> {
                for (WebElement c : all(cell)) {
                    try {
                        c.click();
                        return true;
                    } catch (org.openqa.selenium.StaleElementReferenceException
                             | org.openqa.selenium.ElementClickInterceptedException ignored) {
                        return null;
                    }
                }
                return null;
            });
            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    // ---- booking ---------------------------------------------------------------------------------------------
    @Step("Click Book on the first flight")
    public void bookFirstFlight() {
        WebElement first = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(CARD)).get(0);
        first.findElement(By.xpath(".//button[.//h4[normalize-space()='Book']]")).click();
    }

    /** Round trip: one combined bar (both flights, the total and a Book button) replaces the per-card Book buttons. */
    @Step("Look for the combined Book bar (onward + return)")
    public boolean isBookBarShown() {
        try {
            scrollIntoView(wait.until(ExpectedConditions.presenceOfElementLocated(BOOK_BAR_BUTTON)));
            return isPresent(BOOK_BAR_BUTTON, 5);
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    /** Combined fare shown next to the Book button in the round-trip bar. */
    public int bookBarTotal() {
        WebElement bar = driver.findElement(BOOK_BAR_BUTTON).findElement(By.xpath("./ancestor::div[.//p[contains(.,'₹')] or .//*[contains(text(),'₹')]][1]"));
        String t = bar.findElement(By.xpath(".//*[starts-with(normalize-space(text()),'₹') and not(contains(.,'off'))]")).getText();
        return PriceUtils.parse(t);
    }

    /** One-way: clicking Book opens a "Select fare" pop-up with a Continue button. */
    @Step("Look for the 'Select fare' pop-up")
    public boolean isFareModalDisplayed() { return isPresent(FARE_MODAL_CONTINUE, 10); }
}
