package io.github.geekingdevil.mobile.listeners;

import io.github.geekingdevil.mobile.config.Config;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Retries a failed test up to {@code retry.count} times. Mobile sessions have real sources of flake (emulator
 * boot, system dialogs) and a retry separates those from product defects; the retry count is reported, not hidden.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger LOG = LogManager.getLogger(RetryAnalyzer.class);

    private final int maxRetries;
    private int attempts;

    public RetryAnalyzer() {
        this(Config.get().retryCount());
    }

    RetryAnalyzer(int maxRetries) {
        this.maxRetries = Math.max(0, maxRetries);
    }

    @Override
    public boolean retry(ITestResult result) {
        if (attempts < maxRetries) {
            attempts++;
            LOG.warn("Retrying {} ({}/{}) after: {}", result.getName(), attempts, maxRetries,
                    result.getThrowable() == null ? "unknown failure" : result.getThrowable().getMessage());
            return true;
        }
        return false;
    }

    public int attempts() {
        return attempts;
    }
}
