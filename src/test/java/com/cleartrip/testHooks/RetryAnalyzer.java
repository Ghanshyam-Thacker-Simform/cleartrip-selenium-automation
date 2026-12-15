package com.cleartrip.testHooks;

import org.testng.*;

/**
 * Re-runs a failed test once: the tests drive the live Cleartrip site, and one retry absorbs a one-off page glitch.
 * The failed attempt is reported as a skip (retried), and Allure marks the test as flaky.
 * Override the count with -DmaxRetries=N (0 turns retries off).
 * TestNG creates one instance per test method, so the counter needs no locking.
 */
public class RetryAnalyzer implements IRetryAnalyzer {
    private static final int MAX_RETRIES = Integer.getInteger("maxRetries", 1);
    private int retries;

    @Override
    public boolean retry(ITestResult result) {
        if (retries >= MAX_RETRIES) return false;
        retries++;
        Throwable cause = result.getThrowable();
        System.out.printf("[retry] %s.%s failed (%s), retrying %d/%d%n",
                result.getTestClass().getRealClass().getSimpleName(), result.getMethod().getMethodName(),
                cause == null ? "no exception" : cause.getClass().getSimpleName(), retries, MAX_RETRIES);
        return true;
    }
}
