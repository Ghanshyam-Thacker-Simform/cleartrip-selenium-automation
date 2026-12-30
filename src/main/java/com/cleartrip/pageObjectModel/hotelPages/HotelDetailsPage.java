package com.cleartrip.pageObjectModel.hotelPages;

import com.cleartrip.pageObjectModel.basePage.*;
import com.cleartrip.testHelpers.*;
import io.qameta.allure.*;
import org.openqa.selenium.*;
import java.time.*;
import java.util.*;

public class HotelDetailsPage extends BasePage {
    private static final By NAME = By.xpath("(//h1[normalize-space()])[1]");
    // one card per room plan (Room Only, Room with Breakfast, ...); the price box at the top has the same class but no plan title
    private static final String PLAN = "//div[contains(@class,'inclusionCardWrapper')][./h4[contains(@class,'room--inclusions--header')]]";
    private static final By ROOM_PLAN = By.xpath(PLAN);
    private static final By BOOK = By.xpath(PLAN + "//button[normalize-space()='Book']");
    private static final By NO_MEALS_PLAN = By.xpath(PLAN + "[contains(.,'No meals included')]");
    private static final By BREAKFAST_FILTER = By.xpath(
            "//*[normalize-space(text())='Filter rooms by']/following::p[normalize-space()='Free breakfast'][1]");

    public HotelDetailsPage(WebDriver driver) {
        super(driver);
    }

    @Step("Wait for the hotel details and rooms")
    public HotelDetailsPage waitForRooms() {
        waitForUrlContains("/hotels/details/");
        visible(NAME);
        visible(ROOM_PLAN);
        return this;
    }

    public String hotelName() {
        return text(NAME);
    }

    public boolean headerShows(String text) {
        return isPresent(By.xpath("//p[normalize-space()=\"" + text + "\"]"), 5);
    }

    public boolean headerShowsDate(LocalDate date) {
        return isPresent(By.xpath("//p[contains(normalize-space(),\"" + DateHelper.HOTEL_HEADER.format(date) + "\")]"), 5);
    }

    public List<String> roomPlans() {
        return all(ROOM_PLAN).stream().map(WebElement::getText).toList();
    }

    public int bookButtonCount() {
        return all(BOOK).size();
    }

    public boolean hasPlanWithoutMeals() {
        return !all(NO_MEALS_PLAN).isEmpty();
    }

    public boolean hasBreakfastFilter() {
        return isPresent(BREAKFAST_FILTER, 3);
    }

    // plans load a few at a time, so wait for the ones without meals to go rather than comparing counts
    @Step("Filter rooms by Free breakfast")
    public HotelDetailsPage filterByFreeBreakfast() {
        click(BREAKFAST_FILTER);
        try {
            wait.until(d -> !hasPlanWithoutMeals());
        } catch (TimeoutException e) {
            throw new TimeoutException("Plans without meals are still listed after the Free breakfast filter", e);
        }
        return waitForRooms();
    }
}
