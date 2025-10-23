package org.paradigmas.model;

/**
 * Enumerates the different effects that may be applied to a {@link PlayerTank}.
 */
public enum PlayerEffect {
    /**
     * Makes players ignore all incoming damage.
     */
    INVINCIBILITY(10),
    /**
     * Gives players infinite damage on their bullets.
     */
    OVERKILL(10),
    /**
     * Immobilizes the player.
     */
    STUNNED(1);

    /**
     * In seconds
     */
    final double duration;

    PlayerEffect(int duration) {
        this.duration = duration;
    }
}
