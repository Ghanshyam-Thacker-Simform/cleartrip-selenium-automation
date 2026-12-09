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

    private ScreenshotUtils() {}

    public static Path capture(WebDriver driver, String name) {
        try {
            Files.createDirectories(DIR);
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            String base = name.replaceAll("[^A-Za-z0-9_.-]", "_");
            // Page HTML alongside the screenshot: lets you inspect A/B layouts that only show up on CI runners.
            Files.writeString(DIR.resolve(base + ".html"), driver.getPageSource());
            return Files.write(DIR.resolve(base + ".png"), png);
        } catch (IOException | RuntimeException e) {
            System.err.println("Screenshot failed: " + e.getMessage());
            return null;
        }
    }
}
