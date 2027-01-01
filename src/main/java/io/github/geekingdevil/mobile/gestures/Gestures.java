package io.github.geekingdevil.mobile.gestures;

import io.appium.java_client.AppiumDriver;
import io.github.geekingdevil.mobile.gestures.GestureMath.Stroke;
import io.qameta.allure.Step;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

/**
 * Touch gestures built on the W3C Actions API, so the same code runs on UiAutomator2 and XCUITest without
 * vendor {@code mobile:} scripts. Coordinates come from {@link GestureMath}.
 */
public class Gestures {

    private static final Duration SWIPE_DURATION = Duration.ofMillis(400);
    private static final Duration DRAG_STEP = Duration.ofMillis(60);

    private final AppiumDriver driver;
    private final PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");

    public Gestures(AppiumDriver driver) {
        this.driver = driver;
    }

    public Rectangle screen() {
        Dimension size = driver.manage().window().getSize();
        return new Rectangle(0, 0, size.getHeight(), size.getWidth()); // Selenium order: x, y, height, width
    }

    @Step("Swipe {direction} across the screen")
    public void swipe(Direction direction) {
        swipe(screen(), direction, 0.6);
    }

    @Step("Swipe {direction} on element")
    public void swipe(WebElement element, Direction direction) {
        swipe(element.getRect(), direction, 0.7);
    }

    public void swipe(Rectangle area, Direction direction, double distancePct) {
        Stroke stroke = GestureMath.swipe(area, direction, distancePct);
        stroke(stroke.start(), stroke.end(), SWIPE_DURATION);
    }

    /**
     * Swipe inside {@code area} until {@code locator} is present and displayed, or give up after {@code maxSwipes}.
     * Strokes start close to the area's edge, so widgets in the middle that claim drags do not swallow the scroll.
     */
    @Step("Scroll {direction} until element is visible")
    public WebElement scrollUntilVisible(By locator, Rectangle area, Direction direction, int maxSwipes) {
        for (int i = 0; i <= maxSwipes; i++) {
            List<WebElement> found = driver.findElements(locator);
            for (WebElement candidate : found) {
                if (candidate.isDisplayed()) {
                    return candidate;
                }
            }
            if (i < maxSwipes) {
                swipe(area, direction, 0.8);
            }
        }
        throw new NoSuchElementException("Element " + locator + " not visible after " + maxSwipes + " swipes " + direction);
    }

    @Step("Drag element onto target")
    public void dragAndDrop(WebElement source, WebElement target) {
        dragAndDrop(GestureMath.center(source.getRect()), GestureMath.center(target.getRect()));
    }

    public void dragAndDrop(Point from, Point to) {
        Sequence drag = new Sequence(finger, 0)
                .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), from.getX(), from.getY()))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(new Pause(finger, Duration.ofMillis(300)));
        for (Point p : GestureMath.path(from, to, 8)) {
            drag.addAction(finger.createPointerMove(DRAG_STEP, PointerInput.Origin.viewport(), p.getX(), p.getY()));
        }
        drag.addAction(new Pause(finger, Duration.ofMillis(200)))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(drag));
    }

    @Step("Long-press element for {hold}")
    public void longPress(WebElement element, Duration hold) {
        Point c = GestureMath.center(element.getRect());
        Sequence press = new Sequence(finger, 0)
                .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), c.getX(), c.getY()))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(new Pause(finger, hold))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(press));
    }

    @Step("Tap at ({xPct}, {yPct}) of the screen")
    public void tapPercent(double xPct, double yPct) {
        tap(GestureMath.pointAt(screen(), xPct, yPct));
    }

    public void tap(Point p) {
        Sequence tap = new Sequence(finger, 0)
                .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), p.getX(), p.getY()))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(new Pause(finger, Duration.ofMillis(80)))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(tap));
    }

    private void stroke(Point from, Point to, Duration duration) {
        Sequence swipe = new Sequence(finger, 0)
                .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), from.getX(), from.getY()))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(finger.createPointerMove(duration, PointerInput.Origin.viewport(), to.getX(), to.getY()))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(swipe));
    }
}
