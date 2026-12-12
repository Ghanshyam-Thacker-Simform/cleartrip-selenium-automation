package com.cleartrip.testHooks;

import com.cleartrip.sharedUtilities.*;
import io.qameta.allure.*;
import org.openqa.selenium.*;
import org.testng.*;
import java.io.*;
import java.nio.file.*;

public class TestListener implements ITestListener {
    private static final Path ALLURE_RESULTS = Path.of("target", "allure-results");

    @Override
    public void onStart(ITestContext context) {
        writeAllureEnvironment();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        attachEvidence(result);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        attachEvidence(result);
    }

    private static void attachEvidence(ITestResult result) {
        WebDriver driver = DriverFactory.get();
        if (driver == null) return;
        ScreenshotUtils.Evidence evidence = ScreenshotUtils.capture(driver, result.getMethod().getMethodName());
        if (evidence == null) return;
        Allure.attachment("Screenshot", "image/png", new ByteArrayInputStream(evidence.png()),
                AttachmentOptions.withFileExtension("png"));
        Allure.attachment("Page HTML", "text/html", evidence.html(), AttachmentOptions.withFileExtension("html"));
        Allure.attachment("Page URL", "text/plain", evidence.url(), AttachmentOptions.withFileExtension("txt"));
    }

    private static void writeAllureEnvironment() {
        String runner = System.getenv("GITHUB_ACTIONS") != null
                ? "GitHub Actions (" + System.getenv("RUNNER_OS") + ")"
                : "Local machine";
        String environment = String.join("\n",
                "Base.URL=" + Config.get("baseUrl"),
                "Browser=" + Config.get("browser"),
                "Headless=" + Config.get("headless"),
                "Selenium=" + new BuildInfo().getReleaseLabel(),
                "Java=" + System.getProperty("java.version"),
                "OS=" + System.getProperty("os.name") + " " + System.getProperty("os.version"),
                "Runner=" + runner);
        try {
            Files.createDirectories(ALLURE_RESULTS);
            Files.writeString(ALLURE_RESULTS.resolve("environment.properties"), environment + "\n");
        } catch (IOException e) {
            System.err.println("Could not write Allure environment: " + e.getMessage());
        }
    }
}
