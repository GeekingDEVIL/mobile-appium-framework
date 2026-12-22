package io.github.geekingdevil.mobile.screens;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.qameta.allure.Step;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.WebElement;

/** A 3x3 drag-and-drop puzzle. */
public class DragScreen extends BaseScreen {

    public static final List<String> PIECES = List.of("l1", "c1", "r1", "l2", "c2", "r2", "l3", "c3", "r3");
    public static final String SUCCESS_TEXT = "You made it, click retry if you want to try it again.";

    @AndroidFindBy(accessibility = "Drag-drop-screen")
    @iOSXCUITFindBy(accessibility = "Drag-drop-screen")
    private WebElement screen;

    @AndroidFindBy(accessibility = "button-Retry")
    @iOSXCUITFindBy(accessibility = "button-Retry")
    private WebElement retryButton;

    @AndroidFindBy(accessibility = "renew")
    @iOSXCUITFindBy(accessibility = "renew")
    private WebElement renewButton;

    public DragScreen(AppiumDriver driver) {
        super(driver);
    }

    @Override
    protected WebElement marker() {
        return screen;
    }

    @Step("Drag piece {piece} onto its drop zone")
    public DragScreen placePiece(String piece) {
        WebElement source = visible(accessibility("drag-" + piece));
        WebElement target = visible(accessibility("drop-" + piece));
        gestures.dragAndDrop(source, target);
        return this;
    }

    @Step("Solve the puzzle")
    public DragScreen solve() {
        for (String piece : PIECES) {
            placePiece(piece);
        }
        return this;
    }

    public boolean isSolved() {
        return isPresent(text(SUCCESS_TEXT), Duration.ofSeconds(5));
    }

    @Step("Tap Retry")
    public DragScreen retry() {
        tap(retryButton);
        visible(accessibility("drag-l1"));
        return this;
    }

    public boolean hasPieceToPlace(String piece) {
        return isPresent(accessibility("drag-" + piece), Duration.ofSeconds(3));
    }

    private org.openqa.selenium.By accessibility(String id) {
        return io.appium.java_client.AppiumBy.accessibilityId(id);
    }
}
