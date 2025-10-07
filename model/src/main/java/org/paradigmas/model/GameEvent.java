package org.paradigmas.model;

/**
 * Enumerates the events that may occur during the course of the game.
 *
 * @see GameWorld#fire(GameEvent)
 */
public enum GameEvent {
    SHOOT,
    TANK_DESTROYED,
    BASE_DESTROYED,
    ARMOR_HIT,
    STEEL_HIT,
    BRICK_DESTROYED
}