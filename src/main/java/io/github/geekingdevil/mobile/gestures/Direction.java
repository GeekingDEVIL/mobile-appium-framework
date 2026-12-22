package io.github.geekingdevil.mobile.gestures;

/** Finger travel direction: swiping UP moves content up, i.e. scrolls down. */
public enum Direction {
    UP, DOWN, LEFT, RIGHT;

    public Direction opposite() {
        return switch (this) {
            case UP -> DOWN;
            case DOWN -> UP;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
        };
    }
}
