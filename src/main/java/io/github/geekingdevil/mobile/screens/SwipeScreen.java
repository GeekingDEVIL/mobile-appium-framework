package io.github.geekingdevil.mobile.screens;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.github.geekingdevil.mobile.config.Config;
import io.github.geekingdevil.mobile.config.Platform;
import io.github.geekingdevil.mobile.gestures.Direction;
import io.github.geekingdevil.mobile.gestures.GestureMath;
import io.github.geekingdevil.mobile.util.Waits;
import io.qameta.allure.Step;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;

/** Horizontal carousel plus a long page that needs vertical scrolling to reach the logo. */
public class SwipeScreen extends BaseScreen {

    public static final List<String> CARD_TITLES = List.of(
            "Fully Open Source", "Great community", "JS.Foundation", "Support Videos", "Extendable", "Compatible");

    // Three snap-backs in a row were seen on a slow CI emulator.
    private static final int MAX_SWIPE_ATTEMPTS = 8;

    @AndroidFindBy(accessibility = "Swipe-screen")
    @iOSXCUITFindBy(accessibility = "Swipe-screen")
    private WebElement screen;

    @AndroidFindBy(xpath = "//*[@resource-id='Carousel']")
    @iOSXCUITFindBy(accessibility = "Carousel")
    private WebElement carousel;

    // Each slide wraps an empty "card" frame plus its texts, so the slide, not the card, is what holds the title.
    @AndroidFindBy(xpath = "//*[starts-with(@resource-id, '__CAROUSEL_ITEM_')]")
    @iOSXCUITFindBy(iOSNsPredicate = "name BEGINSWITH '__CAROUSEL_ITEM_'")
    private List<WebElement> slides;

    public SwipeScreen(AppiumDriver driver) {
        super(driver);
    }

    @Override
    protected WebElement marker() {
        return screen;
    }

    /**
     * Swipe one card along. The carousel only turns the page if the finger is still moving when it lifts; a slow
     * emulator can stretch the gap before the lift past Android's 40 ms "finger stopped" limit, and the card then
     * snaps back. A snapped-back swipe is repeated, as a user would do, so this never moves more than one card.
     */
    @Step("Swipe the carousel {direction}")
    public SwipeScreen swipeCarousel(Direction direction) {
        String before = activeCardTitle();
        for (int attempt = 1; attempt <= MAX_SWIPE_ATTEMPTS; attempt++) {
            gestures.swipe(visible(carousel), direction);
            waitUntilCarouselSettles();
            if (!activeCardTitle().equals(before)) {
                break;
            }
        }
        return this;
    }

    /** Title, upper-cased as the app shows it, of the slide that covers the middle of the carousel. */
    public String activeCardTitle() {
        return Waits.until(driver, timeout, "a titled slide in the middle of the carousel", d -> {
            WebElement slide = activeSlide();
            return slide == null ? null : slideTitle(slide);
        });
    }

    private WebElement activeSlide() {
        Rectangle bounds = visible(carousel).getRect();
        return slides.stream().filter(s -> GestureMath.centerWithin(bounds, s.getRect())).findFirst().orElse(null);
    }

    /** Settled means the middle slide is in the same place on two polls in a row. */
    private void waitUntilCarouselSettles() {
        AtomicReference<Rectangle> previous = new AtomicReference<>();
        Waits.until(driver, timeout, "the carousel to stop moving", d -> {
            WebElement slide = activeSlide();
            Rectangle now = slide == null ? null : slide.getRect();
            return now != null && now.equals(previous.getAndSet(now));
        });
    }

    @Step("Scroll down to the WebdriverIO logo")
    public boolean scrollToLogo() {
        By logo = switch (platform) {
            case ANDROID -> By.xpath("//*[@content-desc='WebdriverIO logo']");
            case IOS -> By.id("WebdriverIO logo");
        };
        // The carousel claims drags in every direction, so the stroke has to start below it.
        return gestures.scrollUntilVisible(logo, visible(screen).getRect(), Direction.UP, Config.get().maxSwipes()).isDisplayed();
    }

    /** The slide also holds an icon glyph and a subtitle, so pick the text that is a known title. */
    private String slideTitle(WebElement slide) {
        By texts = By.className(platform == Platform.ANDROID ? "android.widget.TextView" : "XCUIElementTypeStaticText");
        return slide.findElements(texts).stream()
                .map(text -> text.getText().toUpperCase(Locale.ROOT))
                .filter(text -> CARD_TITLES.stream().anyMatch(title -> title.toUpperCase(Locale.ROOT).equals(text)))
                .findFirst().orElse(null);
    }
}
