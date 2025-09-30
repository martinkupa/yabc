package org.paradigmas.model;

public enum PlayerEffect {
    INVINCIBILITY(10), OVERKILL(10), STUNNED(1);

    /** In seconds */
    final double duration;
    PlayerEffect(int duration) {
        this.duration = duration;
    }
}
