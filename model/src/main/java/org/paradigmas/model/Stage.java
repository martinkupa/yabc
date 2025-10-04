package org.paradigmas.model;


import org.jetbrains.annotations.Contract;

import java.util.*;

public class Stage {
    public final int WIDTH, HEIGHT;
    private final List<Actor> actors;
    private final List<Collidable> collidables;
    private final Map<PlayerTank, Bullet> playerBullets;
    private final List<EnemyTank> enemies;
    private final List<Entity> entities;
    private final List<PlayerTank> players;
    private final List<Tile> tiles;
    private int alivePlayers;

    private boolean coreDestroyed;
    private final Random rng = new Random();



    //spawnAttributes
    private final double spawnCooldown; // segundos entre spawns
    private int spawnsRemaining;           // cuantos tanks podemos spawnear
    private double spawnTimeLeft;      // temporizador de spawn
    private double spawnCountdown;

    // metodo para saber si hay un solo powerUP en el mundo
    boolean powerupPresent() {
        for (Entity e : entities)
            if (e instanceof Powerup) return true;
        return false;
    }

    Stage() {
        this.WIDTH = 800;
        this.HEIGHT = 600;
        this.actors = new ArrayList<>();
        this.collidables = new ArrayList<>();
        this.playerBullets = new HashMap<>();
        this.enemies = new ArrayList<>();
        this.entities = new ArrayList<>();
        this.coreDestroyed = false;
        this.spawnsRemaining = 11;
        this.spawnTimeLeft = 60;
        this.spawnCooldown = 5;
        this.alivePlayers = 0;
        this.spawnCountdown = spawnCooldown;
        players = new ArrayList<>();
        tiles = new ArrayList<>();
    }

    void add(Entity entity) {
        if (entity instanceof Collidable c)
            collidables.add(c);

        if (entity instanceof Actor a)
            actors.add(a);

        if (entity instanceof EnemyTank e)
            enemies.add(e);

        if (entity instanceof PlayerTank player) {
            playerBullets.put(player, null);
            players.add(player);
            alivePlayers++;
        }

        if (entity instanceof Bullet bullet && bullet.shooter instanceof PlayerTank player)
            playerBullets.put(player, bullet);

        if (entity instanceof CoreTile core)
            core.getEphemeral().onDeath(() -> this.coreDestroyed = true);

        if (entity instanceof Tile tile)
            tiles.add(tile);

        entities.add(entity);
    }

    void remove(Entity entity) {
        if (entity instanceof Collidable c)
            collidables.remove(c);

        if (entity instanceof Actor a)
            actors.remove(a);

        if (entity instanceof EnemyTank e)
            enemies.remove(e);

        if (entity instanceof PlayerTank p) {
            alivePlayers--;
        }

        if (entity instanceof Bullet bullet && bullet.shooter instanceof PlayerTank player)
            playerBullets.put(player, null);

        if (entity instanceof Tile core)
            tiles.remove(core);

        entities.remove(entity);
    }


    List<Collidable> getCollidables() {
        return Collections.unmodifiableList(collidables);
    }

    List<Actor> getActors() {
        return Collections.unmodifiableList(actors);
    }

    List<EnemyTank> getEnemies() {
        return Collections.unmodifiableList(enemies);
    }
    List<Entity> getEntities() {
        return Collections.unmodifiableList(entities);
    }

    List<PlayerTank> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    @Contract(pure = true)
    Position clampBoxToBounds(final CollisionBox box) {
        int clampedX = Math.clamp(box.position.x(), 0, this.WIDTH - box.width);
        int clampedY = Math.clamp(box.position.y(), 0, this.HEIGHT - box.height);
        return  new Position(clampedX, clampedY);
    }


    EnemyTank spawning(double deltaTime) {
        if (spawnTimeLeft <= 0)
            return null;

        spawnTimeLeft -= deltaTime;
        spawnCountdown -= deltaTime;

        if (spawnCountdown > 0 || spawnsRemaining <= 0)
            return null;

        spawnCountdown = spawnCooldown;
        var pos = findValidPosition();
        if (pos == null)
            return null;
        pos = pos.clampY(0, 20*3);
        var enemy = createRandomEnemy(pos);
        spawnsRemaining--;
        return enemy;
    }

    Position findValidPosition() {
        int MAX_ATTEMPTS = 15;
        int attemps = 0;
        boolean valid;
        CollisionBox box;
        do {
            int sideLength = 20;
            valid = true;
            box = new CollisionBox(new Position(rng.nextInt(WIDTH), rng.nextInt(HEIGHT)), sideLength, sideLength);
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

    private EnemyTank createRandomEnemy(Position pos) {
        double r = rng.nextDouble();
        if (r < 0.50) return new BasicEnemyTank(pos);
        if (r < 0.80) return new FastEnemyTank(pos);
        if (r < 0.95) return new ArmoredEnemyTank(pos);
        return new PowerfulEnemyTank(pos);
    }

    boolean isCleared(){
        return this.enemies.isEmpty() && this.spawnTimeLeft <= 0;
    }

    boolean hasBulletShotBy(PlayerTank player) {
        return playerBullets.get(player) != null;
    }

    boolean isCoreDestroyed() {
        return coreDestroyed;
    }

    //reseteamos el mundo. para el siguiente nivel
//    public void reset(){
//        this.entities.clear();
//        this.actors.clear();
//        this.collidables.clear();
//        this.spawnRemaining = MAX_SPAWN_QUANTITY;
//        this.spawnTimeLeft = MAX_TIME_SPAWN;
//        this.spawnInterval = MAX_SPAWN_INTERVAL;
//        this.livingPlayers = 0;
//    }
}
