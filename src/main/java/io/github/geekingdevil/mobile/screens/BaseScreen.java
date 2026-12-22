package io.github.geekingdevil.mobile.screens;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.support.PageFactory;
import io.github.geekingdevil.mobile.config.Config;
import io.github.geekingdevil.mobile.config.Platform;
import io.github.geekingdevil.mobile.driver.DriverManager;
import io.github.geekingdevil.mobile.gestures.Gestures;
import io.github.geekingdevil.mobile.util.Locators;
import io.github.geekingdevil.mobile.util.Waits;
import io.qameta.allure.Step;
import java.time.Duration;
import java.util.Map;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Base of every screen object. Fields carry both {@code @AndroidFindBy} and {@code @iOSXCUITFindBy}; the
 * {@link AppiumFieldDecorator} picks the one for the running platform, so a test never branches on platform.
 */
public abstract class BaseScreen {

    protected final AppiumDriver driver;
    protected final Platform platform;
    protected final Gestures gestures;
    protected final Duration timeout;

    @SuppressWarnings("this-escape") // PageFactory must see the subclass fields; they are proxies, not state
    protected BaseScreen(AppiumDriver driver) {
        this.driver = driver;
        this.platform = DriverManager.platformOf(driver);
        this.gestures = new Gestures(driver);
        this.timeout = Config.get().explicitWait();
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ofSeconds(2)), this);
    }

    /** The element that proves this screen is on display. */
    protected abstract WebElement marker();

    @Step("Wait for screen to be displayed")
    public <T extends BaseScreen> T waitUntilDisplayed(Class<T> self) {
        Waits.until(driver, timeout).withMessage(getClass().getSimpleName() + " to be displayed")
                .until(d -> marker().isDisplayed());
        return self.cast(this);
    }

    public boolean isDisplayed() {
        try {
            return marker().isDisplayed();
        } catch (RuntimeException e) {
            return false;
        }
    }

    protected WebElement visible(WebElement element) {
        return Waits.until(driver, timeout).until(ExpectedConditions.visibilityOf(element));
    }

    protected WebElement visible(By locator) {
        return Waits.until(driver, timeout).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected boolean isPresent(By locator, Duration within) {
        try {
            Waits.until(driver, within).until(ExpectedConditions.presenceOfElementLocated(locator));
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    protected void tap(WebElement element) {
        visible(element).click();
    }

    protected void type(WebElement field, String text) {
        WebElement input = visible(field);
        input.clear();
        input.sendKeys(text);
    }

    /** Hide the soft keyboard where one is shown; harmless when none is. */
    protected void hideKeyboard() {
        try {
            if (platform == Platform.ANDROID) {
                driver.executeScript("mobile: hideKeyboard");
            } else {
                driver.executeScript("mobile: hideKeyboard", Map.of("keys", new String[] {"return", "done", "Done"}));
            }
        } catch (RuntimeException ignored) {
            // No keyboard, or the keyboard has no dismiss key: nothing to do.
        }
    }

    protected By text(String value) {
        return Locators.text(platform, value);
    }

    protected By testId(String value) {
        return Locators.testId(platform, value);
    }
}
