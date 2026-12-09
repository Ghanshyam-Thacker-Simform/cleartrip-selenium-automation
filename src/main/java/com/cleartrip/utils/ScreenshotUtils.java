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
            Path out = DIR.resolve(name.replaceAll("[^A-Za-z0-9_.-]", "_") + ".png");
            return Files.write(out, png);
        } catch (IOException | RuntimeException e) {
            System.err.println("Screenshot failed: " + e.getMessage());
            return null;
        }
    }
}
