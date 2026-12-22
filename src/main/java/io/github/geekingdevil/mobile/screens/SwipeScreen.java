package io.github.geekingdevil.mobile.screens;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.github.geekingdevil.mobile.config.Config;
import io.github.geekingdevil.mobile.gestures.Direction;
import io.github.geekingdevil.mobile.gestures.GestureMath;
import io.qameta.allure.Step;
import java.util.List;
import java.util.Locale;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;

/** Horizontal carousel plus a long page that needs vertical scrolling to reach the logo. */
public class SwipeScreen extends BaseScreen {

    public static final List<String> CARD_TITLES = List.of(
            "Fully Open Source", "Great community", "JS.Foundation", "Support Videos", "Extendable", "Compatible");

    @AndroidFindBy(accessibility = "Swipe-screen")
    @iOSXCUITFindBy(accessibility = "Swipe-screen")
    private WebElement screen;

    @AndroidFindBy(xpath = "//*[@resource-id='Carousel']")
    @iOSXCUITFindBy(accessibility = "Carousel")
    private WebElement carousel;

    @AndroidFindBy(accessibility = "card")
    @iOSXCUITFindBy(accessibility = "card")
    private List<WebElement> cards;

    public SwipeScreen(AppiumDriver driver) {
        super(driver);
    }

    @Override
    protected WebElement marker() {
        return screen;
    }

    @Step("Swipe the carousel {direction}")
    public SwipeScreen swipeCarousel(Direction direction) {
        gestures.swipe(visible(carousel), direction);
        return this;
    }

    /** Title of the card whose centre sits inside the carousel's bounds, i.e. the one the user sees. */
    public String activeCardTitle() {
        Rectangle bounds = visible(carousel).getRect();
        for (WebElement card : cards) {
            if (card.isDisplayed() && GestureMath.centerWithin(card.getRect(), bounds)) {
                String title = cardTitle(card);
                if (!title.isBlank()) {
                    return title;
                }
            }
        }
        throw new IllegalStateException("No card is centred in the carousel");
    }

    @Step("Scroll down to the WebdriverIO logo")
    public boolean scrollToLogo() {
        By logo = switch (platform) {
            case ANDROID -> By.xpath("//*[@content-desc='WebdriverIO logo']");
            case IOS -> By.id("WebdriverIO logo");
        };
        return gestures.scrollUntilVisible(logo, Direction.UP, Config.get().maxSwipes()).isDisplayed();
    }

    private String cardTitle(WebElement card) {
        // The card's first text node is the upper-cased title.
        List<WebElement> texts = card.findElements(platform == io.github.geekingdevil.mobile.config.Platform.ANDROID
                ? By.className("android.widget.TextView")
                : By.className("XCUIElementTypeStaticText"));
        return texts.isEmpty() ? "" : texts.get(0).getText().toUpperCase(Locale.ROOT);
    }
}
