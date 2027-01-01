package io.github.geekingdevil.mobile.gestures;

import java.util.ArrayList;
import java.util.List;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;

/**
 * Pure coordinate maths behind every gesture, kept free of WebDriver so it is unit-testable without a device.
 * All percentages are 0..1 fractions of the given rectangle.
 */
public final class GestureMath {

    /** Edge inset so a swipe never starts on the status bar, gesture-navigation strip or a screen edge. */
    public static final double EDGE_INSET = 0.1;

    private GestureMath() {
    }

    public record Stroke(Point start, Point end) { }

    /** A point at (xPct, yPct) of the rectangle. */
    public static Point pointAt(Rectangle area, double xPct, double yPct) {
        check(xPct, "xPct");
        check(yPct, "yPct");
        int x = area.getX() + (int) Math.round(area.getWidth() * xPct);
        int y = area.getY() + (int) Math.round(area.getHeight() * yPct);
        return new Point(x, y);
    }

    public static Point center(Rectangle area) {
        return pointAt(area, 0.5, 0.5);
    }

    /**
     * Start and end of a swipe that travels {@code distancePct} of the rectangle's length along {@code direction},
     * centred on the opposite axis and never closer than {@link #EDGE_INSET} to an edge.
     */
    public static Stroke swipe(Rectangle area, Direction direction, double distancePct) {
        check(distancePct, "distancePct");
        double usable = 1 - 2 * EDGE_INSET;
        double travel = Math.min(distancePct, usable);
        double from = 0.5 + travel / 2;
        double to = 0.5 - travel / 2;
        return switch (direction) {
            case UP -> new Stroke(pointAt(area, 0.5, from), pointAt(area, 0.5, to));
            case DOWN -> new Stroke(pointAt(area, 0.5, to), pointAt(area, 0.5, from));
            case LEFT -> new Stroke(pointAt(area, from, 0.5), pointAt(area, to, 0.5));
            case RIGHT -> new Stroke(pointAt(area, to, 0.5), pointAt(area, from, 0.5));
        };
    }

    /** Intermediate points of a drag so the OS sees movement, not a teleport (drop zones often need it). */
    public static List<Point> path(Point from, Point to, int steps) {
        if (steps < 1) {
            throw new IllegalArgumentException("steps must be >= 1");
        }
        List<Point> points = new ArrayList<>(steps);
        for (int i = 1; i <= steps; i++) {
            double t = (double) i / steps;
            points.add(new Point(
                    (int) Math.round(from.getX() + (to.getX() - from.getX()) * t),
                    (int) Math.round(from.getY() + (to.getY() - from.getY()) * t)));
        }
        return points;
    }

    /** True when {@code inner}'s centre lies inside {@code outer}; with the carousel as inner and a slide
     * as outer it tells the slide on show. */
    public static boolean centerWithin(Rectangle inner, Rectangle outer) {
        Point c = center(inner);
        return c.getX() >= outer.getX() && c.getX() <= outer.getX() + outer.getWidth()
                && c.getY() >= outer.getY() && c.getY() <= outer.getY() + outer.getHeight();
    }

    private static void check(double pct, String name) {
        if (pct < 0 || pct > 1 || Double.isNaN(pct)) {
            throw new IllegalArgumentException(name + " must be between 0 and 1, was " + pct);
        }
    }
}
