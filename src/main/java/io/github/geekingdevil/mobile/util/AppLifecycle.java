package io.github.geekingdevil.mobile.util;

import io.appium.java_client.AppiumDriver;
import io.github.geekingdevil.mobile.config.Platform;
import io.github.geekingdevil.mobile.driver.DriverManager;
import io.qameta.allure.Step;
import java.util.Map;

/** App state operations through {@code mobile:} commands that both UiAutomator2 and XCUITest implement. */
public final class AppLifecycle {

    /** Appium app state codes (same on both platforms). */
    public static final int NOT_INSTALLED = 0;
    public static final int NOT_RUNNING = 1;
    public static final int RUNNING_IN_BACKGROUND_SUSPENDED = 2;
    public static final int RUNNING_IN_BACKGROUND = 3;
    public static final int RUNNING_IN_FOREGROUND = 4;

    private final AppiumDriver driver;
    private final String appId;

    public AppLifecycle(AppiumDriver driver, String appId) {
        this.driver = driver;
        this.appId = appId;
    }

    /** Send the app to the background for {@code seconds}, then bring it back (negative = stay in background). */
    @Step("Background the app for {seconds}s")
    public void background(int seconds) {
        driver.executeScript("mobile: backgroundApp", Map.of("seconds", seconds));
    }

    @Step("Query app state")
    public int state() {
        Object result = driver.executeScript("mobile: queryAppState", Map.of(idKey(), appId));
        return ((Number) result).intValue();
    }

    @Step("Terminate the app")
    public void terminate() {
        driver.executeScript("mobile: terminateApp", Map.of(idKey(), appId));
    }

    @Step("Activate the app")
    public void activate() {
        driver.executeScript("mobile: activateApp", Map.of(idKey(), appId));
    }

    private String idKey() {
        return DriverManager.platformOf(driver) == Platform.ANDROID ? "appId" : "bundleId";
    }
}
