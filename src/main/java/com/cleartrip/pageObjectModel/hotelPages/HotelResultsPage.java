package com.cleartrip.pageObjectModel.hotelPages;

import com.cleartrip.pageObjectModel.basePage.*;
import io.qameta.allure.*;
import org.openqa.selenium.*;
import java.util.*;
import java.util.regex.*;

public class HotelResultsPage extends BasePage {
    private static final By HEADING = By.xpath("//h1[starts-with(normalize-space(),'Showing hotels')]");
    private static final By HOTEL_LINK = By.cssSelector("a[href*='/hotels/details/']");
    private static final By CLEAR_ALL = By.xpath("//p[normalize-space()='Clear all']");
    // card text runs together, e.g. "Varanda Do Mar4.34-star Hotel": score 4.3, then 4-star
    private static final Pattern RATING = Pattern.compile("(\\d\\.\\d)\\d-star");
    // skips sponsored "Deal of the day" and "Top picks" cards (they ignore the filters) and the unfiltered
    // "Other hotels near ..." list at the end
    private static final String MATCHING_HOTELS_SCRIPT =
            "const end = [...document.querySelectorAll('h1, h2, p')]"
            + ".find(e => /^(That.s all the options|Other hotels near)/i.test(e.textContent.trim()));"
            + "return [...document.querySelectorAll(\"a[href*='/hotels/details/']\")]"
            + ".filter(a => !end || (end.compareDocumentPosition(a) & Node.DOCUMENT_POSITION_PRECEDING))"
            + ".map(a => a.textContent)"
            + ".filter(t => !/DEAL OF THE DAY|TOP PICKS/.test(t.toUpperCase()));";

    public HotelResultsPage(WebDriver driver) {
        super(driver);
    }

    @Step("Wait for hotel results")
    public HotelResultsPage waitForResults() {
        waitForUrlContains("/hotels/results");
        visible(HEADING);
        visible(HOTEL_LINK);
        return this;
    }

    public String headingText() {
        return text(HEADING);
    }

    @SuppressWarnings("unchecked")
    public List<String> matchingHotelTexts() {
        return (List<String>) runScript(MATCHING_HOTELS_SCRIPT);
    }

    @Step("Wait until the URL has {name}={value}")
    public HotelResultsPage waitForUrlParam(String name, String value) {
        wait.until(d -> Objects.equals(value, urlParam(name)));
        return waitForResults();
    }

    @Step("Open the '{label}' filter")
    public HotelResultsPage openChip(String label) {
        click(By.xpath("//div[@id='hotels_srp-filter-chips-root']//p[starts-with(normalize-space(),'" + label + "')]"));
        return this;
    }

    @Step("Choose filter option '{option}'")
    public HotelResultsPage chooseOption(String option) {
        click(By.xpath("//*[normalize-space(text())='" + option + "']"));
        click(By.xpath("//*[normalize-space(text())='Apply']"));
        return this;
    }

    public boolean headerContains(String text) {
        return isPresent(By.xpath("//*[contains(normalize-space(text()),'" + text + "')]"), 5);
    }

    // guest scores (e.g. 4.3) of the hotels that match the filters; new hotels have no score yet
    public List<Double> guestRatings() {
        return matchingHotelTexts().stream().map(RATING::matcher).filter(Matcher::find)
                .map(m -> Double.parseDouble(m.group(1))).toList();
    }

    @Step("Clear all filters")
    public HotelResultsPage clearAllFilters() {
        click(CLEAR_ALL);
        return this;
    }

    public String hotelCardText(int index) {
        return all(HOTEL_LINK).get(index).getAttribute("textContent");
    }

    // the details page opens in a new tab
    @Step("Open hotel number {index} in the list")
    public HotelDetailsPage openHotel(int index) {
        Set<String> before = driver.getWindowHandles();
        WebElement card = all(HOTEL_LINK).get(index);
        scrollIntoView(card);
        card.click();
        wait.until(d -> d.getWindowHandles().size() > before.size());
        for (String window : driver.getWindowHandles()) {
            if (!before.contains(window)) driver.switchTo().window(window);
        }
        return new HotelDetailsPage(driver).waitForRooms();
    }
}
