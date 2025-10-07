package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;

/**
 * Visitor pattern interface for concrete game entities.
 *
 * <p>This interface provides default (no-op) {@code visit(...)} methods for every
 * entity type used in the game model. Implementors can override only the methods
 * they need. Several specific visit methods delegate to broader categories (for
 * example, {@link #visit(PlayerTank)} delegates to {@link #visit(Tank)}).</p>
 */
@NotNullByDefault
public interface EntityVisitor {
    default void visit(Entity entity) {
    }

    default void visit(Bullet bullet) {
        visit((Entity) bullet);
    }

    default void visit(Tank tank) {
        visit((Entity) tank);
    }

    default void visit(Powerup up) {
        visit((Entity) up);
    }

    default void visit(Tile tile) {
        visit((Entity) tile);
    }

    default void visit(PlayerTank playerTank) {
        visit((Tank) playerTank);
    }

    default void visit(EnemyTank enemyTank) {
        visit((Tank) enemyTank);
    }

    default void visit(EnemyTank.Fast fastEnemyTank) {
        visit((EnemyTank) fastEnemyTank);
    }

    default void visit(EnemyTank.Powerful powerfulEnemyTank) {
        visit((EnemyTank) powerfulEnemyTank);
    }

    default void visit(EnemyTank.Basic basicEnemyTank) {
        visit((EnemyTank) basicEnemyTank);
    }

    default void visit(EnemyTank.Armored armoredEnemyTank) {
        visit((EnemyTank) armoredEnemyTank);
    }

    default void visit(CoreTile coreTile) {
        visit((Tile) coreTile);
    }

    default void visit(WaterTile waterTile) {
        visit((Tile) waterTile);
    }

    default void visit(ForestTile forestTile) {
        visit((Tile) forestTile);
    }

    default void visit(SteelTile steelTile) {
        visit((Tile) steelTile);
    }

    default void visit(BrickTile brickTile) {
        visit((Tile) brickTile);
    }

    default void visit(DestroyedTank destroyedTank) {
        visit((Tile) destroyedTank);
    }

    default void visit(PowerupGrenade powerupGrenade) {
        visit((Powerup) powerupGrenade);
    }

    default void visit(PowerupHelmet powerupHelmet) {
        visit((Powerup) powerupHelmet);
    }

    default void visit(PowerupStar powerupStar) {
        visit((Powerup) powerupStar);
    }
}
