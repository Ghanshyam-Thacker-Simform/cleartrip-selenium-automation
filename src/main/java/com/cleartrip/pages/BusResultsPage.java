package com.cleartrip.pages;

import com.cleartrip.utils.PriceUtils;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** https://www.cleartrip.com/bus/results */
public class BusResultsPage extends BasePage {
    // "763 Buses found" = <p>763</p><p>Buses found</p>
    private static final By FOUND_COUNT = By.xpath("//p[normalize-space()='Buses found']/preceding-sibling::p[1]");
    private static final By SELECT_SEAT = By.xpath("//button[.//h4[normalize-space()='Select seat']]");
    private static final By FARE = By.xpath("//h2[starts-with(normalize-space(),'₹')]");
    // Departure and arrival times are the two large paragraphs on every card.
    private static final By TIMES = By.xpath("//p[contains(@class,'fs-20') and contains(.,':')]");
    private static final By DATE_TAB = By.cssSelector("[data-testid='date-tabs'] [data-testid='date-val']");

    private static final DateTimeFormatter TAB_LABEL = DateTimeFormatter.ofPattern("EEE, dd MMM", Locale.ENGLISH);

    public BusResultsPage(WebDriver driver) { super(driver); }

    @Step("Wait for bus results to load")
    public BusResultsPage waitForResults() {
        waitForUrlContains("/bus/results");
        wait.until(ExpectedConditions.visibilityOfElementLocated(SELECT_SEAT));
        return this;
    }

    public int foundCount() { return Integer.parseInt(text(FOUND_COUNT).replaceAll("[^0-9]", "")); }

    /** Filter pills (AC, Non-AC, Seater, Sleeper) expose data-testid="pill-title". */
    @Step("Apply bus filter '{title}'")
    public BusResultsPage applyPill(String title) {
        click(By.xpath("//p[@data-testid='pill-title'][normalize-space()='" + title + "']"));
        return this;
    }

    /** Departure-time filter row, e.g. "6PM - 12AM". */
    @Step("Filter departure time: {label}")
    public BusResultsPage applyDepartureWindow(String label) {
        click(By.xpath("//p[normalize-space()='" + label + "']"));
        return this;
    }

    @Step("Sort by Cheapest")
    public BusResultsPage sortByCheapest() {
        click(By.xpath("//p[normalize-space()='Cheapest']"));
        return this;
    }

    public List<Integer> visibleFares() {
        return all(FARE).stream().map(e -> PriceUtils.parse(e.getText())).collect(Collectors.toList());
    }

    /** Departure times only (every second large time paragraph), as "h:mm AM/PM". */
    public List<String> visibleDepartureTimes() {
        List<WebElement> t = all(TIMES);
        return java.util.stream.IntStream.range(0, t.size()).filter(i -> i % 2 == 0)
                .mapToObj(i -> t.get(i).getText().trim()).collect(Collectors.toList());
    }


    /** True when the first bus has an enabled "Select seat" button. */
    @Step("Open seat selection on the first bus")
    public boolean isSelectSeatReadyOnFirstBus() {
        WebElement btn = wait.until(ExpectedConditions.visibilityOfElementLocated(SELECT_SEAT));
        return btn.isEnabled();
    }

    /** "30 seats available" label under the first Select seat button. */
    public String firstBusSeatsLabel() {
        return text(By.xpath("(//button[.//h4[normalize-space()='Select seat']])[1]/following-sibling::p"));
    }

    public List<String> dateTabs() {
        return all(DATE_TAB).stream().map(e -> e.getText().trim()).collect(Collectors.toList());
    }

    /** Clicks the date tab labelled like "Thu, 10 Dec". */
    @Step("Click the {date} date tab")
    public void clickDateTab(LocalDate date) {
        String label = TAB_LABEL.format(date);
        click(By.xpath("//*[@data-testid='date-tabs']//*[@data-testid='date-val'][normalize-space()='" + label + "']"));
    }
}
