package io.github.geekingdevil.mobile.alerts;

import io.appium.java_client.AppiumDriver;
import io.github.geekingdevil.mobile.config.Platform;
import io.github.geekingdevil.mobile.driver.DriverManager;
import io.github.geekingdevil.mobile.util.Locators;
import io.github.geekingdevil.mobile.util.Waits;
import io.qameta.allure.Step;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * The OS alert dialog (React Native {@code Alert.alert}). The WebDriver alert API works on both platforms for
 * accepting, but reading title and message separately needs the native view hierarchy.
 */
public final class NativeAlert {

    // Stock Android titles are android:id/alertTitle, AppCompat's are <app>:id/alertTitle, and React Native's own
    // accessible title is <app>:id/alert_title.
    private static final By ANDROID_TITLE = By.xpath(
            "//*[contains(@resource-id, ':id/alertTitle') or contains(@resource-id, ':id/alert_title')]");
    private static final By ANDROID_MESSAGE = By.id("android:id/message");
    private static final By IOS_ALERT = By.className("XCUIElementTypeAlert");

    private final AppiumDriver driver;
    private final Platform platform;

    private NativeAlert(AppiumDriver driver) {
        this.driver = driver;
        this.platform = DriverManager.platformOf(driver);
    }

    @Step("Wait for a native alert")
    public static NativeAlert waitFor(AppiumDriver driver, Duration timeout) {
        Waits.until(driver, timeout).withMessage("native alert").until(ExpectedConditions.alertIsPresent());
        return new NativeAlert(driver);
    }

    /** Whether an alert shows up within {@code within}; for asserting that an action opens none. */
    public static boolean appearsWithin(AppiumDriver driver, Duration within) {
        try {
            Waits.until(driver, within).until(ExpectedConditions.alertIsPresent());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public static boolean isPresent(AppiumDriver driver) {
        try {
            driver.switchTo().alert();
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    public String title() {
        return switch (platform) {
            case ANDROID -> driver.findElement(ANDROID_TITLE).getText();
            case IOS -> iosTexts().get(0);
        };
    }

    public String message() {
        return switch (platform) {
            case ANDROID -> driver.findElement(ANDROID_MESSAGE).getText();
            case IOS -> {
                List<String> texts = iosTexts();
                yield texts.size() > 1 ? texts.get(1) : "";
            }
        };
    }

    @Step("Accept the alert")
    public void accept() {
        driver.switchTo().alert().accept();
    }

    @Step("Tap alert button {label}")
    public void tap(String label) {
        By button = switch (platform) {
            case ANDROID -> By.xpath("//android.widget.Button[translate(@text,'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ')="
                    + Locators.xpathLiteral(label.toUpperCase(java.util.Locale.ROOT)) + "]");
            case IOS -> By.xpath("//XCUIElementTypeAlert//XCUIElementTypeButton[@name=" + Locators.xpathLiteral(label) + "]");
        };
        driver.findElement(button).click();
    }

    private List<String> iosTexts() {
        WebElement alert = driver.findElement(IOS_ALERT);
        return alert.findElements(By.className("XCUIElementTypeStaticText")).stream().map(WebElement::getText).toList();
    }
}
