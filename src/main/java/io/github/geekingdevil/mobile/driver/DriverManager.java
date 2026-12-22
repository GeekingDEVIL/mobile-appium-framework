package io.github.geekingdevil.mobile.driver;

import io.appium.java_client.AppiumDriver;
import io.github.geekingdevil.mobile.config.Config;
import io.github.geekingdevil.mobile.config.Platform;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** One driver per test thread. Screens and listeners read it from here instead of passing it around. */
public final class DriverManager {

    private static final Logger LOG = LogManager.getLogger(DriverManager.class);
    private static final ThreadLocal<AppiumDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static AppiumDriver start(Config config) {
        AppiumDriver driver = DriverFactory.create(config);
        DRIVER.set(driver);
        return driver;
    }

    public static AppiumDriver driver() {
        AppiumDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("No driver on this thread: call DriverManager.start() first");
        }
        return driver;
    }

    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    public static Platform platform() {
        return platformOf(driver());
    }

    public static Platform platformOf(AppiumDriver driver) {
        org.openqa.selenium.Platform p = driver.getCapabilities().getPlatformName();
        return p != null && p.toString().equalsIgnoreCase("ios") ? Platform.IOS : Platform.ANDROID;
    }

    public static void quit() {
        AppiumDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } catch (RuntimeException e) {
                LOG.warn("Driver quit failed: {}", e.getMessage());
            } finally {
                DRIVER.remove();
            }
        }
    }
}
