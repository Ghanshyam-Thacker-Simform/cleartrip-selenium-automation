package com.cleartrip.pageObjectModel.busPages;

import com.cleartrip.pageObjectModel.basePage.*;
import com.cleartrip.sharedUtilities.*;
import io.qameta.allure.*;
import org.openqa.selenium.*;
import java.time.*;
import java.time.format.*;
import java.util.*;

public class BusSearchPage extends BasePage {
    private static final By FROM = By.id("departure");
    private static final By TO = By.id("arrival");
    private static final By SWAP = By.xpath("//input[@id='departure']/ancestor::div[contains(@class,'field-1')]/following-sibling::div[1]//*[name()='svg']");
    private static final By DATE = By.xpath("//button[normalize-space()='Search Buses']/preceding::p[contains(@class,'ml-4')][1]");
    private static final By NEXT_MONTH = By.cssSelector(".rdp [data-testid='rightArrow']");
    private static final By SEARCH_BUTTON = By.xpath("//button[normalize-space()='Search Buses']");
    private static final DateTimeFormatter MONTH_HEADING = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);

    public BusSearchPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open the bus search page")
    public BusSearchPage open() {
        driver.get(Config.get("baseUrl") + "/bus");
        visible(FROM);
        return this;
    }

    @Step("Set Leaving from: {city}")
    public BusSearchPage setFrom(String city) {
        type(FROM, city);
        click(cityOption(city));
        return this;
    }

    @Step("Set Going to: {city}")
    public BusSearchPage setTo(String city) {
        type(TO, city);
        click(cityOption(city));
        return this;
    }

    @Step("Swap Leaving from and Going to")
    public BusSearchPage swapCities() {
        click(SWAP);
        return this;
    }

    public String fromValue() {
        return visible(FROM).getAttribute("value");
    }

    public String toValue() {
        return visible(TO).getAttribute("value");
    }

    @Step("Pick journey date {date}")
    public BusSearchPage pickDate(LocalDate date) {
        click(DATE);
        By monthHeading = By.xpath("//h3[normalize-space()='" + MONTH_HEADING.format(date) + "']");
        for (int i = 0; i < 12 && !isPresent(monthHeading, 1); i++) {
            click(NEXT_MONTH);
        }
        click(By.xpath("//table[contains(@class,'rdp-table')]//button[contains(@class,'rdp-day') and not(@disabled)"
                + " and not(contains(@class,'rdp-day_outside')) and normalize-space()='" + date.getDayOfMonth() + "']"));
        return this;
    }

    @Step("Click Search Buses")
    public void clickSearch() {
        click(SEARCH_BUTTON);
    }

    public boolean isFormShown() {
        return isPresent(FROM, 10) && isPresent(TO, 5);
    }

    public boolean isOnSearchPage() {
        return !currentUrl().contains("/bus/results");
    }

    private static By cityOption(String city) {
        return By.xpath("//*[normalize-space(text())='" + city + "']");
    }
}
