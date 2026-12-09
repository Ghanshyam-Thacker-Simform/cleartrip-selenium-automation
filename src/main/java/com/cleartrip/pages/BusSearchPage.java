package com.cleartrip.pages;

import com.cleartrip.config.Config;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** https://www.cleartrip.com/bus - the search form. */
public class BusSearchPage extends BasePage {
    private static final By FROM = By.id("departure");
    private static final By TO = By.id("arrival");
    // Date box shows e.g. "Wed, Dec 02"; it sits right before the Search Buses button.
    private static final By DATE = By.xpath("//button[normalize-space()='Search Buses']/preceding::p[contains(@class,'ml-4')][1]");
    private static final By DAY_ANY = By.cssSelector("div.DayPicker-Day");
    private static final By SEARCH_BTN = By.xpath("//button[normalize-space()='Search Buses']");
    private static final By NEXT_MONTH = By.xpath("//h3[contains(@class,'') and string-length(normalize-space())>8]/parent::div/following-sibling::div[1]");
    private static final DateTimeFormatter MONTH_HEADING = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);

    public BusSearchPage(WebDriver driver) { super(driver); }

    @Step("Open the Cleartrip bus search page")
    public BusSearchPage open() {
        driver.get(Config.get("baseUrl") + "/bus");
        visible(FROM);
        return this;
    }

    @Step("Set Leaving from: {city}")
    public BusSearchPage setFrom(String city) {
        type(FROM, city);
        click(By.xpath("//*[normalize-space(text())='" + city + "']"));
        return this;
    }

    @Step("Set Going to: {city}")
    public BusSearchPage setTo(String city) {
        type(TO, city);
        click(By.xpath("//*[normalize-space(text())='" + city + "']"));
        return this;
    }

    public String fromValue() { return visible(FROM).getAttribute("value"); }

    public String toValue() { return visible(TO).getAttribute("value"); }

    /**
     * The bus calendar is react-day-picker (rdp-*): a month heading (h3 "December 2026"), a next-month arrow
     * and enabled day buttons labelled by day number only, so we page to the right month first.
     */
    @Step("Pick journey date {date}")
    public BusSearchPage pickDate(LocalDate date) {
        click(DATE);
        String month = MONTH_HEADING.format(date);
        for (int i = 0; i < 12 && !isPresent(By.xpath("//h3[normalize-space()='" + month + "']"), 1); i++) {
            click(NEXT_MONTH);
        }
        click(By.xpath("//table[contains(@class,'rdp-table')]//button[contains(@class,'rdp-day') and not(@disabled)"
                + " and not(contains(@class,'rdp-day_outside')) and normalize-space()='" + date.getDayOfMonth() + "']"));
        return this;
    }

    @Step("Click Search Buses")
    public void clickSearch() { click(SEARCH_BTN); }

    public boolean isOnSearchPage() { return !currentUrl().contains("/bus/results"); }
}
