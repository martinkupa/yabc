package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;

@NotNullByDefault
public enum Facing {
    UP(new Position(0, -1)), DOWN(new Position(0, 1)), LEFT(new Position(-1, 0)), RIGHT(new Position(1, 0));

    public final Position direction;

    Facing(Position direction) {
        assert direction.getNorm() == 1;
        this.direction = direction;
    }

    public static Facing getRandomFacing() {
        return values()[(int) (Math.random() * values().length)];
    }

}
