package com.cleartrip.sharedUtilities;

import org.openqa.selenium.*;
import java.io.*;
import java.nio.file.*;

public final class ScreenshotUtils {
    private static final Path DIR = Path.of("target", "screenshots");

    public record Evidence(byte[] png, String html, String url) {}

    private ScreenshotUtils() {}

    public static Evidence capture(WebDriver driver, String name) {
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Evidence evidence = new Evidence(png, driver.getPageSource(), driver.getCurrentUrl());
            String fileName = name.replaceAll("[^A-Za-z0-9_.-]", "_");
            Files.createDirectories(DIR);
            Files.write(DIR.resolve(fileName + ".png"), png);
            Files.writeString(DIR.resolve(fileName + ".html"), evidence.html());
            return evidence;
        } catch (IOException | RuntimeException e) {
            System.err.println("Screenshot failed: " + e.getMessage());
            return null;
        }
    }
}
