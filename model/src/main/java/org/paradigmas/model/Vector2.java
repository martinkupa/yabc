package org.paradigmas.model;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNullByDefault;

@NotNullByDefault
public record Vector2(int x, int y) {
    public static final Vector2 ZERO = new Vector2(0, 0);

    @Contract(pure = true)
    public Vector2 add(int x, int y) {
        return new Vector2(this.x() + x, this.y() + y);
    }

    @Contract(pure = true)
    public Vector2 add(Vector2 other) {
        return add(other.x(), other.y());
    }

    @Contract(pure = true)
    public Vector2 scale(double scale) {
        return new Vector2((int) (x() * scale), (int) (y() * scale));
    }

    @Contract(pure = true)
    public Vector2 subtract(int x, int y) {
        return new Vector2(this.x() - x, this.y() - y);
    }

    @Contract(pure = true)
    public Vector2 subtract(Vector2 other) {
        return subtract(other.x(), other.y());
    }

    @Contract(pure = true)
    public double getNorm() {
        return Math.sqrt(x() * x() + y() * y());
    }

    @Contract(pure = true)
    public Vector2 setX(int x) {
        return new Vector2(x, y());
    }

    @Contract(pure = true)
    public Vector2 setY(int y) {
        return new Vector2(x(), y);
    }

    @Contract(pure = true)
    public Vector2 clampX(int min, int max) {
        return new Vector2(Math.clamp(x(), min, max), y());
    }

    @Contract(pure = true)
    public Vector2 clampY(int min, int max) {
        return new Vector2(x(), Math.clamp(y(), min, max));
    }

    @Contract(pure = true)
    public Vector2 projectOntoMajorAxis() {
        if (Math.abs(x()) <= Math.abs(y()))
            return this.setY(0);
        return this.setX(0);
    }
}