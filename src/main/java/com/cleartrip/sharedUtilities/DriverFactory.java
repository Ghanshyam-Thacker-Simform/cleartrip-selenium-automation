package com.cleartrip.sharedUtilities;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.edge.*;
import org.openqa.selenium.firefox.*;
import org.openqa.selenium.manager.*;
import java.io.*;
import java.time.*;
import java.util.*;

public final class DriverFactory {
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {}

    public static WebDriver get() {
        return DRIVER.get();
    }

    public static void start() {
        boolean headless = Config.getBool("headless");
        WebDriver driver = switch (Config.get("browser").toLowerCase()) {
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();
                if (headless) options.addArguments("-headless");
                options.addArguments("--width=1920", "--height=1080");
                yield new FirefoxDriver(options);
            }
            case "edge" -> {
                EdgeOptions options = new EdgeOptions();
                if (headless) options.addArguments("--headless=new");
                options.addArguments("--window-size=1920,1080", "--no-sandbox", "--disable-dev-shm-usage");
                yield new EdgeDriver(options);
            }
            default -> {
                ChromeOptions options = new ChromeOptions();
                if (headless) options.addArguments("--headless=new");
                options.addArguments("--window-size=1920,1080", "--no-sandbox", "--disable-dev-shm-usage",
                        "--disable-gpu", "--disable-notifications", "--lang=en-US");
                yield startChrome(options);
            }
        };
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(Config.getInt("pageLoadTimeout")));
        if (!headless) driver.manage().window().maximize();
        DRIVER.set(driver);
    }

    // An old chromedriver on PATH beats Selenium Manager and fails on a version mismatch, so retry without it
    private static WebDriver startChrome(ChromeOptions options) {
        try {
            return new ChromeDriver(options);
        } catch (SessionNotCreatedException e) {
            String driverPath = SeleniumManager.getInstance()
                    .getBinaryPaths(List.of("--browser", "chrome", "--skip-driver-in-path"))
                    .getDriverPath();
            ChromeDriverService service = new ChromeDriverService.Builder()
                    .usingDriverExecutable(new File(driverPath)).build();
            return new ChromeDriver(service, options);
        }
    }

    public static void quit() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            driver.quit();
            DRIVER.remove();
        }
    }
}
