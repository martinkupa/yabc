package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;

/**
 * That which can act, either on themselves or the world around them.
 */
@NotNullByDefault
public interface Actor {
    Act getAct();

    abstract class Act {

        /**
         * Plays an act which may change the state of the world.
         *
         * @param world     The world on which the act will be played
         * @param deltaTime The time elapsed in seconds since the last act.
         */
        abstract void play(GameWorld world, double deltaTime);
    }
}
