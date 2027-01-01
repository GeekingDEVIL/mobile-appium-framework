package io.github.geekingdevil.mobile.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.geekingdevil.mobile.gestures.Direction;
import io.github.geekingdevil.mobile.gestures.GestureMath;
import io.github.geekingdevil.mobile.gestures.GestureMath.Stroke;
import java.util.List;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class GestureMathTest {

    // Selenium's Rectangle takes (x, y, height, width).
    private static final Rectangle SCREEN = new Rectangle(0, 0, 2000, 1000);
    private static final Rectangle ELEMENT = new Rectangle(100, 500, 200, 800);

    @Test
    public void pointAtAndCenter() {
        assertThat(GestureMath.pointAt(SCREEN, 0, 0)).isEqualTo(new Point(0, 0));
        assertThat(GestureMath.pointAt(SCREEN, 1, 1)).isEqualTo(new Point(1000, 2000));
        assertThat(GestureMath.center(ELEMENT)).isEqualTo(new Point(500, 600));
        assertThatThrownBy(() -> GestureMath.pointAt(SCREEN, 1.2, 0)).hasMessageContaining("xPct");
    }

    @DataProvider(name = "directions")
    public Object[][] directions() {
        return new Object[][] {{Direction.UP}, {Direction.DOWN}, {Direction.LEFT}, {Direction.RIGHT}};
    }

    @Test(dataProvider = "directions")
    public void swipeMovesTheFingerInTheNamedDirectionAndStaysOffTheEdges(Direction direction) {
        Stroke s = GestureMath.swipe(SCREEN, direction, 0.9);
        switch (direction) {
            case UP -> {
                assertThat(s.start().getY()).isGreaterThan(s.end().getY());
                assertThat(s.start().getX()).isEqualTo(s.end().getX());
            }
            case DOWN -> assertThat(s.start().getY()).isLessThan(s.end().getY());
            case LEFT -> {
                assertThat(s.start().getX()).isGreaterThan(s.end().getX());
                assertThat(s.start().getY()).isEqualTo(s.end().getY());
            }
            case RIGHT -> assertThat(s.start().getX()).isLessThan(s.end().getX());
        }
        for (Point p : List.of(s.start(), s.end())) {
            assertThat(p.getX()).isBetween(100, 900);
            assertThat(p.getY()).isBetween(200, 1800);
        }
    }

    @Test
    public void swipeDistanceIsHonouredWithinTheElement() {
        Stroke s = GestureMath.swipe(ELEMENT, Direction.LEFT, 0.5);
        assertThat(s.start()).isEqualTo(new Point(700, 600));
        assertThat(s.end()).isEqualTo(new Point(300, 600));
    }

    @Test
    public void pathEndsExactlyAtTheTargetAndHasTheRequestedSteps() {
        List<Point> path = GestureMath.path(new Point(0, 0), new Point(100, 50), 4);
        assertThat(path).hasSize(4).last().isEqualTo(new Point(100, 50));
        assertThat(path.get(1)).isEqualTo(new Point(50, 25));
        assertThatThrownBy(() -> GestureMath.path(new Point(0, 0), new Point(1, 1), 0)).hasMessageContaining("steps");
    }

    @Test
    public void centerWithinTellsTheActiveCarouselCard() {
        // Bounds from a Pixel emulator (x, y, height, width): slide 0 on show, slide 1 peeking in from the right.
        Rectangle carousel = new Rectangle(0, 1098, 774, 1080);
        assertThat(GestureMath.centerWithin(carousel, new Rectangle(0, 1098, 774, 919))).isTrue();
        assertThat(GestureMath.centerWithin(carousel, new Rectangle(919, 1098, 774, 161))).as("peeking slide").isFalse();
    }

    @Test
    public void scrollStrokeStartsBelowTheCarousel() {
        // Bounds from a Pixel emulator: the scrollable screen, and the carousel's bottom edge inside it.
        Stroke s = GestureMath.swipe(new Rectangle(0, 63, 2090, 1080), Direction.UP, 0.8);
        assertThat(s.start().getY()).isGreaterThan(1852);
    }
}
