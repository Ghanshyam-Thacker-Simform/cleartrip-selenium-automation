package com.cleartrip.listeners;

import com.cleartrip.config.Config;
import com.cleartrip.driver.DriverFactory;
import com.cleartrip.utils.ScreenshotUtils;
import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import org.openqa.selenium.BuildInfo;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * On failure or skip: saves a screenshot and the page HTML to target/screenshots/ and attaches them, with the URL,
 * to the Allure test. Runs before @AfterMethod quits the browser, and before Allure's own listener closes the test
 * (Allure orders itself to finish last), so the attachments land on the right test.
 */
public class TestListener implements ITestListener {
    private static final Path ALLURE_RESULTS = Paths.get("target", "allure-results");

    @Override
    public void onStart(ITestContext context) {
        writeAllureEnvironment();
    }

    @Override
    public void onTestFailure(ITestResult result) { attachEvidence(result); }

    @Override
    public void onTestSkipped(ITestResult result) { attachEvidence(result); }

    private static void attachEvidence(ITestResult result) {
        WebDriver driver = DriverFactory.get();
        if (driver == null) return; // the browser never started, nothing to capture
        ScreenshotUtils.Evidence evidence = ScreenshotUtils.capture(driver, result.getMethod().getMethodName());
        if (evidence == null) return;
        Allure.attachment("Screenshot", "image/png", new ByteArrayInputStream(evidence.png()),
                AttachmentOptions.withFileExtension("png"));
        Allure.attachment("Page HTML", "text/html", evidence.html(), AttachmentOptions.withFileExtension("html"));
        Allure.attachment("Page URL", "text/plain", evidence.url(), AttachmentOptions.withFileExtension("txt"));
    }

    /** The "Environment" panel of the Allure report: what this run was executed against. */
    private static void writeAllureEnvironment() {
        boolean ci = System.getenv("GITHUB_ACTIONS") != null;
        String env = String.join("\n",
                "Base.URL=" + Config.get("baseUrl"),
                "Browser=" + Config.get("browser"),
                "Headless=" + Config.get("headless"),
                "Selenium=" + new BuildInfo().getReleaseLabel(),
                "Java=" + System.getProperty("java.version"),
                "OS=" + System.getProperty("os.name") + " " + System.getProperty("os.version"),
                "Runner=" + (ci ? "GitHub Actions (" + System.getenv("RUNNER_OS") + ")" : "Local machine"));
        try {
            Files.createDirectories(ALLURE_RESULTS);
            Files.writeString(ALLURE_RESULTS.resolve("environment.properties"), env + "\n");
        } catch (IOException e) {
            System.err.println("Could not write Allure environment: " + e.getMessage());
        }
    }
}
