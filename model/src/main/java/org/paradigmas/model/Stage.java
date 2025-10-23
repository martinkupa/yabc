package org.paradigmas.model;


import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Represents the current state of a game level.
 * <p>
 * This class aggregates all entities belonging to the level,
 * provides methods for complex state queries.
 */
@NotNullByDefault
class Stage {
    public final int WIDTH, HEIGHT;
    final List<Actor> actors;
    final List<Collidable> collidables;
    final Map<PlayerTank, @Nullable Bullet> playerBullets;
    final List<EnemyTank> enemies;
    final List<Entity> entities;
    final List<PlayerTank> players;
    final List<Tile> tiles;
    final double spawnCooldown;
    private final Random rng = new Random();
    @Nullable Powerup powerup;
    int alivePlayers;
    boolean coreDestroyed;
    int spawnsRemaining;
    double spawnTimeLeft;
    double spawnCountdown;

    Stage() {
        this.WIDTH = 800;
        this.HEIGHT = 600;
        this.actors = new ArrayList<>();
        this.collidables = new ArrayList<>();
        this.playerBullets = new HashMap<>();
        this.enemies = new ArrayList<>();
        this.entities = new ArrayList<>();
        this.powerup = null;
        this.coreDestroyed = false;
        this.spawnsRemaining = 11;
        this.spawnTimeLeft = 60;
        this.spawnCooldown = 5;
        this.alivePlayers = 0;
        this.spawnCountdown = spawnCooldown;
        players = new ArrayList<>();
        tiles = new ArrayList<>();
    }

    boolean isPowerupPresent() {
        return powerup != null;
    }

    @Contract(pure = true)
    Vector2 clampBoxToBounds(final CollisionBox box) {
        int clampedX = Math.clamp(box.position.x(), 0, this.WIDTH - box.width);
        int clampedY = Math.clamp(box.position.y(), 0, this.HEIGHT - box.height);
        return new Vector2(clampedX, clampedY);
    }


    /**
     * Search for a random, non-colliding position inside the stage. The method performs a
     * bounded number of attempts and returns {@code null} when no valid location is found.
     *
     * @return a valid {@link Vector2} for spawning or {@code null} if none found.
     */
    @Nullable Vector2 findValidPosition() {
        return findValidPosition(Vector2.ZERO, new Vector2(WIDTH, HEIGHT));
    }

    /**
     * Search for a random, non-colliding position inside the stage in the bounds specified.
     * The method performs a bounded number of attempts and returns {@code null} when no
     * valid location is found.
     *
     * @return a valid {@link Vector2} for spawning or {@code null} if none found
     * @throws IllegalArgumentException if topLeft and bottomRight are swapped.
     */
    @Nullable Vector2 findValidPosition(Vector2 topLeft, Vector2 bottomRight) throws IllegalArgumentException {
        final int MAX_ATTEMPTS = 15;
        final int sideLength = 20;
        int attemps = 0;
        boolean valid;
        CollisionBox box;
        do {
            valid = true;
            var randomPosition = new Vector2(rng.nextInt(topLeft.x(), bottomRight.x()), rng.nextInt(topLeft.y(), bottomRight.y()));
            box = new CollisionBox(randomPosition, sideLength, sideLength);
            box.position = clampBoxToBounds(box);

            for (var tile : tiles)
                if (tile.getCollisionBox().isColliding(box)) {
                    valid = false;
                    break;
                }
            attemps++;
        } while (!valid && attemps < MAX_ATTEMPTS);
        if (valid)
            return box.position;
        return null;
    }

    boolean areAllPlayersDead() {
        return alivePlayers == 0;
    }

    boolean isCleared() {
        return this.enemies.isEmpty() && this.spawnTimeLeft <= 0;
    }

    boolean hasBulletShotBy(PlayerTank player) {
        return playerBullets.get(player) != null;
    }

    boolean isCoreDestroyed() {
        return coreDestroyed;
    }
}
