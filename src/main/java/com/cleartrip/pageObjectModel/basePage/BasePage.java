package com.cleartrip.pageObjectModel.basePage;

import com.cleartrip.sharedUtilities.*;
import io.qameta.allure.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import java.net.*;
import java.nio.charset.*;
import java.time.*;
import java.util.*;

public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    private static final By FLIGHT_POPUP_CLOSE = By.cssSelector("[data-testid='closeIcon']");
    private static final By HOTEL_LOGIN_INPUT = By.id("mobile");
    private static final By HOTEL_LOGIN_CLOSE = By.xpath(
            "//input[@id='mobile']/ancestor::div[contains(@class,'brLoginNew')]//div[contains(@class,'nmx-1')]");

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.getInt("explicitWait")));
        wait.ignoring(StaleElementReferenceException.class);
    }

    protected WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected List<WebElement> all(By by) {
        return driver.findElements(by);
    }

    protected String text(By by) {
        return visible(by).getText().trim();
    }

    protected void click(By by) {
        try {
            wait.until(d -> clickIfReady(ExpectedConditions.elementToBeClickable(by).apply(d)));
        } catch (TimeoutException e) {
            throw new TimeoutException("Could not click " + by, e);
        }
    }

    private boolean clickIfReady(WebElement element) {
        if (element == null) return false;
        try {
            element.click();
        } catch (ElementClickInterceptedException e) {
            scrollIntoView(element);
            try {
                element.click();
            } catch (ElementClickInterceptedException again) {
                jsClick(element);
            }
        }
        return true;
    }

    protected void type(By by, String text) {
        WebElement element = visible(by);
        element.click();
        element.clear();
        element.sendKeys(text);
    }

    protected void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click()", element);
    }

    protected void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'})", element);
    }

    protected Object runScript(String script, Object... args) {
        return ((JavascriptExecutor) driver).executeScript(script, args);
    }

    protected boolean isPresent(By by, int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds)).until(ExpectedConditions.visibilityOfElementLocated(by));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    @Step("Close login pop-ups if shown")
    public void dismissPopups() {
        if (isPresent(FLIGHT_POPUP_CLOSE, 2)) {
            for (WebElement close : all(FLIGHT_POPUP_CLOSE)) {
                try {
                    close.click();
                } catch (RuntimeException ignored) {
                }
            }
        }
        if (isPresent(HOTEL_LOGIN_INPUT, 2)) {
            try {
                click(HOTEL_LOGIN_CLOSE);
                wait.until(ExpectedConditions.invisibilityOfElementLocated(HOTEL_LOGIN_INPUT));
            } catch (TimeoutException ignored) {
            }
        }
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    public String urlParam(String name) {
        String url = currentUrl();
        if (!url.contains("?")) return null;
        for (String pair : url.substring(url.indexOf('?') + 1).split("&")) {
            String[] keyValue = pair.split("=", 2);
            if (keyValue[0].equals(name)) {
                return keyValue.length > 1 ? URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8) : "";
            }
        }
        return null;
    }

    public void waitForUrlContains(String fragment) {
        wait.until(ExpectedConditions.urlContains(fragment));
    }
}
