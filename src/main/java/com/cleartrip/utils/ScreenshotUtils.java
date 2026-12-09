package com.cleartrip.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class ScreenshotUtils {
    private static final Path DIR = Paths.get("target", "screenshots");

    /** What the browser showed at the moment a test failed or was skipped. */
    public record Evidence(byte[] png, String html, String url) {}

    private ScreenshotUtils() {}

    /**
     * Screenshot, page HTML and URL of the current page; the PNG and HTML are also written to target/screenshots/.
     * The HTML lets you inspect A/B layouts that only show up on CI runners. Returns null if the browser is gone.
     */
    public static Evidence capture(WebDriver driver, String name) {
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Evidence evidence = new Evidence(png, driver.getPageSource(), driver.getCurrentUrl());
            String base = name.replaceAll("[^A-Za-z0-9_.-]", "_");
            Files.createDirectories(DIR);
            Files.writeString(DIR.resolve(base + ".html"), evidence.html());
            Files.write(DIR.resolve(base + ".png"), png);
            return evidence;
        } catch (IOException | RuntimeException e) {
            System.err.println("Screenshot failed: " + e.getMessage());
            return null;
        }
    }
}
