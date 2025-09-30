package org.paradigmas.model;

/**
 * That which can act, either on themselves or the world around them.
 */
public interface Actor {
    Act getAct();

    abstract class Act {
        abstract void play(GameWorld world, double deltaTime);
    }
}
