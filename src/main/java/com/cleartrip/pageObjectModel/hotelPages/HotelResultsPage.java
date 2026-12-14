package com.cleartrip.pageObjectModel.hotelPages;

import com.cleartrip.pageObjectModel.basePage.*;
import io.qameta.allure.*;
import org.openqa.selenium.*;
import java.util.*;

public class HotelResultsPage extends BasePage {
    private static final By HEADING = By.xpath("//h1[starts-with(normalize-space(),'Showing hotels')]");
    private static final By HOTEL_LINK = By.cssSelector("a[href*='/hotels/details/']");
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
        wait.until(d -> value.equals(urlParam(name)));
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
}
