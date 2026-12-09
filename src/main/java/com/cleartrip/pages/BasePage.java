package com.cleartrip.pages;

import com.cleartrip.config.Config;
import io.qameta.allure.Step;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Shared Selenium helpers. Locator policy for every page object:
 *   1. id / data-testid / name / placeholder / aria-label        (most stable)
 *   2. human-readable semantic classes (DayPicker-*, dropdown__item, home-page-submit-container)
 *   3. visible text anchored to a stable container
 * Generated CSS-in-JS classes (sc-xxxx, hashed names) are never used.
 */
public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    // Flights pop-up close icon, and the hotels login modal (anchored on its stable #mobile input).
    private static final By FLIGHT_POPUP_CLOSE = By.cssSelector("[data-testid='closeIcon']");
    private static final By HOTEL_LOGIN_INPUT = By.id("mobile");
    private static final By HOTEL_LOGIN_CLOSE = By.xpath(
            "//input[@id='mobile']/ancestor::div[contains(@class,'brLoginNew')]//div[contains(@class,'nmx-1')]");

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.getInt("explicitWait")));
    }

    protected WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected WebElement present(By by) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(by));
    }

    /**
     * Clicks once the element is clickable. Scrolls, then falls back to a JS click, when something overlaps it, and
     * finds it again when the page re-renders it in between (e.g. a suggestion list refreshing after typing).
     */
    protected void click(By by) {
        for (int attempt = 1; ; attempt++) {
            WebElement el = wait.until(ExpectedConditions.elementToBeClickable(by));
            try {
                try {
                    el.click();
                } catch (ElementClickInterceptedException e) {
                    scrollIntoView(el);
                    try { el.click(); } catch (ElementClickInterceptedException e2) { jsClick(el); }
                }
                return;
            } catch (StaleElementReferenceException e) {
                if (attempt == 3) throw e;
            }
        }
    }

    protected void jsClick(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click()", el);
    }

    protected void scrollIntoView(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'})", el);
    }

    protected void type(By by, String text) {
        WebElement el = visible(by);
        el.click();
        el.clear();
        el.sendKeys(text);
    }

    protected boolean isPresent(By by, int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds)).until(ExpectedConditions.visibilityOfElementLocated(by));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected boolean isGone(By by, int seconds) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(seconds)).until(ExpectedConditions.invisibilityOfElementLocated(by));
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected List<WebElement> all(By by) { return driver.findElements(by); }

    protected String text(By by) { return visible(by).getText().trim(); }

    /** Closes whichever login pop-up the current page shows (flights: closeIcon, hotels: OTP modal). */
    @Step("Close login pop-ups if shown")
    public void dismissPopups() {
        if (isPresent(FLIGHT_POPUP_CLOSE, 2)) {
            all(FLIGHT_POPUP_CLOSE).forEach(c -> { try { c.click(); } catch (RuntimeException ignored) { } });
        }
        if (isPresent(HOTEL_LOGIN_INPUT, 2)) {
            try { click(HOTEL_LOGIN_CLOSE); } catch (RuntimeException ignored) { }
            isGone(HOTEL_LOGIN_INPUT, 3);
        }
    }

    public String currentUrl() { return driver.getCurrentUrl(); }

    /** Reads a query-string parameter from the current URL; null if absent. */
    public String urlParam(String name) {
        String url = currentUrl();
        int q = url.indexOf('?');
        if (q < 0) return null;
        for (String pair : url.substring(q + 1).split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv[0].equals(name)) return kv.length > 1 ? java.net.URLDecoder.decode(kv[1], java.nio.charset.StandardCharsets.UTF_8) : "";
        }
        return null;
    }

    public void waitForUrlContains(String fragment) {
        wait.until(ExpectedConditions.urlContains(fragment));
    }
}
