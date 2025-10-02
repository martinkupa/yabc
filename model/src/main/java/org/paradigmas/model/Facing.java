package org.paradigmas.model;

public enum Facing {
    UP, DOWN, LEFT, RIGHT;

    public static Facing getRandomFacing() {
        return values()[(int) (Math.random() * values().length)];
    }
}
