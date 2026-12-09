package com.cleartrip.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/** https://www.cleartrip.com/hotels/results */
public class HotelResultsPage extends BasePage {
    private static final By HEADING = By.xpath("//h1[starts-with(normalize-space(),'Showing hotels')]");
    // Each card is wrapped in a link to /hotels/details/... that opens in a new tab.
    private static final By HOTEL_LINK = By.cssSelector("a[href*='/hotels/details/']");
    private static final By FILTER_BAR = By.id("hotels_srp-filter-chips-root");

    public HotelResultsPage(WebDriver driver) { super(driver); }

    @Step("Wait for hotel results to load")
    public HotelResultsPage waitForResults() {
        waitForUrlContains("/hotels/results");
        visible(HEADING);
        visible(HOTEL_LINK);
        return this;
    }

    public String headingText() { return text(HEADING); }

    public int hotelCount() { return all(HOTEL_LINK).size(); }

    public List<WebElement> hotelLinks() { return all(HOTEL_LINK); }

    /**
     * Text of every card that answers the search itself. Skips the sponsored "DEAL OF THE DAY" cards (promoted, they
     * ignore the star/sort filters) and stops where the site appends unfiltered suggestions after the last match
     * ("That's all the options for your search!", then "Other hotels near ..."). Read in one script call because the
     * list lazy-loads and re-renders, which makes WebElements stale.
     */
    @SuppressWarnings("unchecked")
    public List<String> organicHotelTexts() {
        return (List<String>) ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "const end = [...document.querySelectorAll('h1, h2, p')]"
                + ".find(e => /^(That.s all the options|Other hotels near)/i.test(e.textContent.trim()));"
                + "return [...document.querySelectorAll(arguments[0])]"
                + ".filter(a => !end || (end.compareDocumentPosition(a) & Node.DOCUMENT_POSITION_PRECEDING))"
                + ".map(a => a.textContent)"
                + ".filter(t => !t.toUpperCase().includes('DEAL OF THE DAY'));",
                "a[href*='/hotels/details/']");
    }

    /** Waits for the results to re-render with the given query parameter (e.g. starFilter=4). */
    @Step("Wait until the URL has {name}={value}")
    public HotelResultsPage waitForUrlParam(String name, String value) {
        wait.until(d -> value.equals(urlParam(name)));
        return waitForResults();
    }

    public boolean isFilterBarShown() { return isPresent(FILTER_BAR, 5); }

    /** Opens the filter/sort chip by its visible label, e.g. "Star category" or "Sort by: Recommended". */
    @Step("Open the '{startsWith}' filter")
    public HotelResultsPage openChip(String startsWith) {
        click(By.xpath("//div[@id='hotels_srp-filter-chips-root']//p[starts-with(normalize-space(),'" + startsWith + "')]"));
        return this;
    }

    /** Picks an option in the open filter/sort panel and confirms with Apply. */
    @Step("Choose filter option '{label}'")
    public HotelResultsPage chooseOption(String label) {
        click(By.xpath("//*[normalize-space(text())='" + label + "']"));
        click(By.xpath("//*[normalize-space(text())='Apply']"));
        return this;
    }

    /** Header summary such as "1 room, 2 guests" and "02 Dec'26 03 Dec'26". */
    public boolean headerContains(String fragment) {
        return isPresent(By.xpath("//*[contains(normalize-space(text()),'" + fragment + "')]"), 5);
    }

    public String firstHotelHref() { return hotelLinks().get(0).getAttribute("href"); }
}
