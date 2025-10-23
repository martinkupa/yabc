package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;

@NotNullByDefault
public enum Facing {
    UP(new Vector2(0, -1)), DOWN(new Vector2(0, 1)), LEFT(new Vector2(-1, 0)), RIGHT(new Vector2(1, 0));

    public final Vector2 direction;

    Facing(Vector2 direction) {
        assert direction.getNorm() == 1;
        this.direction = direction;
    }

    public static Facing getRandomFacing() {
        return values()[(int) (Math.random() * values().length)];
    }

}
