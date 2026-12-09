package com.cleartrip.driver;

import com.cleartrip.config.Config;
import org.openqa.selenium.SessionNotCreatedException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.manager.SeleniumManager;

import java.io.File;
import java.time.Duration;
import java.util.List;

/** Thread-safe driver holder. Driver binaries are resolved by the built-in Selenium Manager. */
public final class DriverFactory {
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {}

    public static WebDriver get() { return DRIVER.get(); }

    public static void start() {
        boolean headless = Config.getBool("headless");
        WebDriver driver;
        switch (Config.get("browser").toLowerCase()) {
            case "firefox" -> {
                FirefoxOptions o = new FirefoxOptions();
                if (headless) o.addArguments("-headless");
                o.addArguments("--width=1920", "--height=1080");
                driver = new FirefoxDriver(o);
            }
            case "edge" -> {
                EdgeOptions o = new EdgeOptions();
                if (headless) o.addArguments("--headless=new");
                o.addArguments("--window-size=1920,1080", "--no-sandbox", "--disable-dev-shm-usage");
                driver = new EdgeDriver(o);
            }
            default -> {
                ChromeOptions o = new ChromeOptions();
                if (headless) o.addArguments("--headless=new");
                // Required on CI Linux runners; harmless locally.
                o.addArguments("--window-size=1920,1080", "--no-sandbox", "--disable-dev-shm-usage",
                        "--disable-gpu", "--disable-notifications", "--lang=en-US");
                driver = startChrome(o);
            }
        }
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(Config.getInt("pageLoadTimeout")));
        if (!headless) driver.manage().window().maximize();
        DRIVER.set(driver);
    }

    /**
     * A chromedriver left on the PATH (e.g. /usr/local/bin) takes priority over Selenium Manager and fails with
     * "session not created" when its version differs from Chrome. On that error, ask Selenium Manager for a
     * matching driver while ignoring the PATH, and retry once.
     */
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
        WebDriver d = DRIVER.get();
        if (d != null) {
            try { d.quit(); } finally { DRIVER.remove(); }
        }
    }
}
