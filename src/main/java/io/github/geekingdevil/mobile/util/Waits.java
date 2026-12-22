package io.github.geekingdevil.mobile.util;

import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import java.util.function.Function;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.FluentWait;

/** One wait policy for the whole framework: poll every 250 ms, ignore the exceptions a re-rendering UI throws. */
public final class Waits {

    private Waits() {
    }

    public static FluentWait<WebDriver> until(AppiumDriver driver, Duration timeout) {
        return new FluentWait<WebDriver>(driver)
                .withTimeout(timeout)
                .pollingEvery(Duration.ofMillis(250))
                .ignoring(NoSuchElementException.class, StaleElementReferenceException.class);
    }

    public static <T> T until(AppiumDriver driver, Duration timeout, String description, Function<WebDriver, T> condition) {
        return until(driver, timeout).withMessage(description).until(condition);
    }
}
