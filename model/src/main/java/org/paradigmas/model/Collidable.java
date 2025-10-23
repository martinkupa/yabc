package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;

/**
 * That which has a presence on the world.
 */
@NotNullByDefault
public interface Collidable {
    CollisionBox getCollisionBox();

    void collideWith(GameWorld world, Collidable collidable);

    default void collideWith(GameWorld world, Bullet bullet) {
    }

    default void collideWith(GameWorld world, Tank tank) {
    }

    default void collideWith(GameWorld world, Powerup up) {
    }

    default void collideWith(GameWorld world, Tile tile) {
    }

    default void collideWith(GameWorld world, PlayerTank playerTank) {
        collideWith(world, (Tank) playerTank);
    }

    default void collideWith(GameWorld world, EnemyTank enemyTank) {
        collideWith(world, (Tank) enemyTank);
    }

    default void collideWith(GameWorld world, EnemyTank.Fast fastEnemyTank) {
        collideWith(world, (EnemyTank) fastEnemyTank);
    }

    default void collideWith(GameWorld world, EnemyTank.Powerful powerfulEnemyTank) {
        collideWith(world, (EnemyTank) powerfulEnemyTank);
    }

    default void collideWith(GameWorld world, EnemyTank.Basic basicEnemyTank) {
        collideWith(world, (EnemyTank) basicEnemyTank);
    }

    default void collideWith(GameWorld world, EnemyTank.Armored armoredEnemyTank) {
        collideWith(world, (EnemyTank) armoredEnemyTank);
    }

    default void collideWith(GameWorld world, CoreTile coreTile) {
        collideWith(world, (Tile) coreTile);
    }

    default void collideWith(GameWorld world, WaterTile waterTile) {
        collideWith(world, (Tile) waterTile);
    }

    default void collideWith(GameWorld world, ForestTile forestTile) {
        collideWith(world, (Tile) forestTile);
    }

    default void collideWith(GameWorld world, SteelTile steelTile) {
        collideWith(world, (Tile) steelTile);
    }

    default void collideWith(GameWorld world, BrickTile brickTile) {
        collideWith(world, (Tile) brickTile);
    }

    default void collideWith(GameWorld world, DestroyedTank destroyedTank) {
        collideWith(world, (Tile) destroyedTank);
    }

    default void collideWith(GameWorld world, PowerupGrenade powerupGrenade) {
        collideWith(world, (Powerup) powerupGrenade);
    }

    default void collideWith(GameWorld world, PowerupHelmet powerupHelmet) {
        collideWith(world, (Powerup) powerupHelmet);
    }

    default void collideWith(GameWorld world, PowerupStar powerupStar) {
        collideWith(world, (Powerup) powerupStar);
    }
}
