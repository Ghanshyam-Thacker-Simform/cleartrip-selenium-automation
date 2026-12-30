package com.cleartrip.pageObjectModel.busPages;

import com.cleartrip.pageObjectModel.basePage.*;
import com.cleartrip.testHelpers.*;
import io.qameta.allure.*;
import org.openqa.selenium.*;
import java.time.*;
import java.util.*;

public class BusResultsPage extends BasePage {
    private static final By FOUND_COUNT = By.xpath("//p[normalize-space()='Buses found']/preceding-sibling::p[1]");
    private static final By SELECT_SEAT = By.xpath("//button[.//h4[normalize-space()='Select seat']]");
    private static final By FIRST_BUS_SEATS = By.xpath("(//button[.//h4[normalize-space()='Select seat']])[1]/following-sibling::p");
    private static final By FARE = By.xpath("//h2[starts-with(normalize-space(),'₹')]");
    private static final By OPERATOR_OPTION = By.xpath("(//h4[normalize-space()='Bus operator']/parent::div//div[contains(@class,'truncate')]/div)[1]");
    private static final By CARD_OPERATOR = By.xpath("//div[contains(@class,'tupple')]/div[1]/div[1]/p[1]");
    // each card shows departure then arrival time
    private static final By TIMES = By.xpath("//p[contains(@class,'fs-20') and contains(.,':')]");

    public BusResultsPage(WebDriver driver) {
        super(driver);
    }

    @Step("Wait for bus results")
    public BusResultsPage waitForResults() {
        waitForUrlContains("/bus/results");
        visible(SELECT_SEAT);
        return this;
    }

    public int foundCount() {
        return PriceHelper.parse(text(FOUND_COUNT));
    }

    @Step("Apply bus filter '{title}'")
    public BusResultsPage applyFilter(String title) {
        click(By.xpath("//p[@data-testid='pill-title'][normalize-space()='" + title + "']"));
        return this;
    }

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
        return all(FARE).stream().map(e -> PriceHelper.parse(e.getText())).toList();
    }

    public List<String> visibleDepartureTimes() {
        List<WebElement> times = all(TIMES);
        List<String> departures = new ArrayList<>();
        for (int i = 0; i < times.size(); i += 2) {
            departures.add(times.get(i).getText().trim());
        }
        return departures;
    }

    public boolean isSelectSeatEnabled() {
        return visible(SELECT_SEAT).isEnabled();
    }

    public String firstBusSeatsLabel() {
        return text(FIRST_BUS_SEATS);
    }

    @Step("Click the {date} date tab")
    public void clickDateTab(LocalDate date) {
        click(By.xpath("//*[@data-testid='date-tabs']//*[@data-testid='date-val'][normalize-space()='"
                + DateHelper.DATE_TAB.format(date) + "']"));
    }

    public String firstOperatorOption() {
        return text(OPERATOR_OPTION);
    }

    @Step("Tick or untick the first bus operator")
    public BusResultsPage toggleFirstOperator() {
        scrollIntoView(visible(OPERATOR_OPTION));
        int before = foundCount();
        click(OPERATOR_OPTION);
        wait.until(d -> foundCount() != before);
        return this;
    }

    public List<String> visibleOperators() {
        return all(CARD_OPERATOR).stream().map(e -> e.getText().trim()).distinct().toList();
    }
}
