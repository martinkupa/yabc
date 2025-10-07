package org.paradigmas.model;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNullByDefault;

@NotNullByDefault
public record Position(int x, int y) {
    public static final Position ZERO = new Position(0, 0);

    @Contract(pure = true)
    public Position add(int x, int y) {
        return new Position(this.x() + x, this.y() + y);
    }

    @Contract(pure = true)
    public Position add(Position other) {
        return add(other.x(), other.y());
    }

    @Contract(pure = true)
    public Position scale(double scale) {
        return new Position((int) (x() * scale), (int) (y() * scale));
    }

    @Contract(pure = true)
    public Position subtract(int x, int y) {
        return new Position(this.x() - x, this.y() - y);
    }

    @Contract(pure = true)
    public Position subtract(Position other) {
        return subtract(other.x(), other.y());
    }

    @Contract(pure = true)
    public double getNorm() {
        return Math.sqrt(x() * x() + y() * y());
    }

    @Contract(pure = true)
    public Position setX(int x) {
        return new Position(x, y());
    }

    @Contract(pure = true)
    public Position setY(int y) {
        return new Position(x(), y);
    }

    @Contract(pure = true)
    public Position clampX(int min, int max) {
        return new Position(Math.clamp(x(), min, max), y());
    }

    @Contract(pure = true)
    public Position clampY(int min, int max) {
        return new Position(x(), Math.clamp(y(), min, max));
    }

    @Contract(pure = true)
    public Position projectOntoMajorAxis() {
        if (Math.abs(x()) <= Math.abs(y()))
            return this.setY(0);
        return this.setX(0);
    }
}