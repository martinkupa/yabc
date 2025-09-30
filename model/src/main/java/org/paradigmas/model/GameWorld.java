package org.paradigmas.model;


import java.util.*;
import java.util.function.Consumer;

import static org.paradigmas.model.ConstraintViolationException.Constraint.*;

public class GameWorld {
    private static final SequencedSet<PlayerAction> NO_ACTIONS = Collections.unmodifiableSequencedSet(new LinkedHashSet<>());

    public final int width, height;

    private final List<Actor> actors;
    private final List<Collidable> collidables;
    private final List<CollisionHandler<?, ?>> collisionHandlers;
    private final Map<PlayerTank, Bullet> playerBullets;
    private final List<EnemyTank> enemies;
    private final List<Entity> entities;
    private final Queue<DeferredOperation<? extends Entity>> toBePerformed;
    private boolean deferOperations;

    private int livingPlayers;
    private boolean baseIsAlive;
    private int gainedLevels;
    private final Random rng = new Random();



    //spawnAttributes
    private static final int MAX_SPAWN_QUANTITY = 10;
    private static final double MAX_TIME_SPAWN = 60;
    private static final double MAX_SPAWN_INTERVAL = 5;
    private int spawnRemaining;           // cuantos tanks podemos spawnear
    private double spawnTimeLeft;      // temporizador de spawn
    private double spawnInterval;      // segundos entre spawns
    private double spawnCooldown;



    private final List<Consumer<GameEvent>> eventListeners = new ArrayList<>();


    //Eventos del juego
    public void addGameEventListener(Consumer<GameEvent> listener) {
        eventListeners.add(listener);
    }

    void activateGameEvent (GameEvent event) {
        for (var l : eventListeners) {
            l.accept(event);
        }
    }
    // metodo para saber si hay un solo powerUP en el mundo
    private boolean powerupPresent() {
        for (Entity e : entities)
            if (e instanceof Powerup) return true;
        return false;
    }

    /** The {@code SequenceSet<PlayerAction>} iterates in insertion order. */
    private final Map<PlayerTank, SequencedSet<PlayerAction>> queuedActions;

    public GameWorld() {
        this.width = 800;
        this.height = 600;
        this.actors = new ArrayList<>();
        this.collidables = new ArrayList<>();
        this.collisionHandlers = new ArrayList<>();
        this.playerBullets = new HashMap<>();
        this.enemies = new ArrayList<>();
        this.entities = new ArrayList<>();
        this.queuedActions = new HashMap<>();
        this.toBePerformed = new ArrayDeque<>();
        this.deferOperations = false;

        this.baseIsAlive = true;
        this.livingPlayers = 0;
        this.gainedLevels = 0;

        collisionHandlers.add(new CollisionHandler<>(Bullet.class, Bullet.class){
            @Override
            protected void onCollision(Bullet bullet1, Bullet bullet2) {
                bullet1.getEphemeral().notifyDeath();
                bullet2.getEphemeral().notifyDeath();
            }
        });

        collisionHandlers.add(new CollisionHandler<>(Tank.class, Bullet.class){
            @Override
            protected void onCollision(Tank tank, Bullet bullet) {
                if (bullet.shooter != tank)
                    bullet.getEphemeral().notifyDeath();
            }
        });

        collisionHandlers.add(new CollisionHandler<>(PlayerTank.class, Bullet.class) {
            @Override
            protected void onCollision(PlayerTank player, Bullet bullet) {
                if (bullet.shooter instanceof PlayerTank && bullet.shooter != player)
                    player.applyEffect(PlayerEffect.STUNNED);
                else if (bullet.shooter instanceof EnemyTank)
                    player.getKillable().takeDamage(bullet.damage);
            }
        });

        collisionHandlers.add(new CollisionHandler<>(EnemyTank.class, Bullet.class) {
            @Override
            protected void onCollision(EnemyTank enemy, Bullet bullet) {
                if (bullet.shooter instanceof PlayerTank)
                    enemy.getKillable().takeDamage(bullet.damage);
            }
        });

        collisionHandlers.add(new CollisionHandler<>(Tile.class, Bullet.class) {
            @Override
            protected void onCollision(Tile tile, Bullet bullet) {
                if (tile instanceof WaterTile || tile instanceof ForestTile)
                    return;

                if (tile instanceof Killable killableTile) {
                    boolean died = killableTile.getKillable().takeDamage(bullet.damage);
                    if (died) {
                        if (tile instanceof BrickTile) {
                            activateGameEvent(GameEvent.BRICK_DESTROYED);
                        } else if (tile instanceof CoreTile) {
                            activateGameEvent(GameEvent.BASE_DESTROYED);
                        }
                    }
                } else {
                    if (tile instanceof SteelTile) {
                        activateGameEvent(GameEvent.STEEL_HIT);
                    }
                }
                bullet.getEphemeral().notifyDeath();
            }
        });

        collisionHandlers.add(new CollisionHandler<>(PlayerTank.class, Powerup.class) {
            @Override
            protected void onCollision(PlayerTank player, Powerup powerup) {
                powerup.getConsumption().consumedBy(player);
            }
        });


        collisionHandlers.add(new CollisionHandler<>(Tank.class, Tank.class) {
            @Override
            protected void onCollision(Tank tank1, Tank tank2) {
                var direction = Tank.findDisplacementDirection(tank1, tank2);
                var displacements = CollisionBox.computeDisplacements(tank1.getCollisionBox(), tank2.getCollisionBox(), direction);
                tank1.getCollisionBox().position = tank1.getPosition().add(displacements[0]);
                tank2.getCollisionBox().position = tank2.getPosition().add(displacements[1]);
            }
        });

        collisionHandlers.add(new CollisionHandler<>(Tank.class, Tile.class) {
            @Override
            protected void onCollision(Tank tank, Tile tile) {
                if (tile instanceof ForestTile)
                    return;

                tank.getCollisionBox().displaceIfOverlapping(tile.getCollisionBox());
            }
        });

        startSpawning(MAX_SPAWN_QUANTITY,MAX_TIME_SPAWN,MAX_SPAWN_INTERVAL);
    }

    <T extends Entity> DeferredOperation<T> registerEntityWhenPossible(T entity) {
        var operation = new DeferredOperation<>(() -> {
            registerEntity(entity);
            return entity;
        });
        if (!this.deferOperations)
            operation.run();
        else
            toBePerformed.add(operation);
        return operation;
    }

    // TODO make idempotent
    public <T extends Entity> void registerEntity(T entity) throws ConstraintViolationException {
        if (this.deferOperations)
            throw new ConstraintViolationException(ENTITIES_MODIFIED_ON_ADVANCED);
        validateConstraints(entity);

        if (entity instanceof Ephemeral e)
            e.getEphemeral().onDeath(() -> removeEntityWhenPossible(entity));

        if (entity instanceof Collidable c)
            collidables.add(c);

        if (entity instanceof Actor a)
            actors.add(a);

        if (entity instanceof EnemyTank e) {
            e.getKillable().onDeath(() -> {
                registerEntityWhenPossible(new DestroyedTank(e.getPosition()));
                activateGameEvent(GameEvent.TANK_DESTROYED);
                // 20% de probabilidad de aparecer un powerup, sólo si no hay otro powerup ya
                if (!powerupPresent() && rng.nextDouble() < 0.8) {
                    // elegir powerup aleatorio entre los 3 obligatorios
                    int choose = rng.nextInt(3);
                    Powerup p;
                    Position spawnPos = new Position(rng.nextInt(800-20),rng.nextInt(600-20));
                    switch (choose) {
                        case 0 -> p = new PowerupGrenade(spawnPos);
                        case 1 -> p = new PowerupHelmet(spawnPos);
                        default -> p = new PowerupStar(spawnPos);
                    }
                    registerEntityWhenPossible(p).ignoreFailure();
                }
            });
            enemies.add(e);
        }

        if (entity instanceof PlayerTank player) {
            queuedActions.put(player, new LinkedHashSet<>());
            playerBullets.put(player, null);
            this.livingPlayers++;
        }

        if (entity instanceof CoreTile c)
            c.getKillable().onDeath(this::gameOver);
        entities.add(entity);
    }

    <T extends Entity> DeferredOperation<T> removeEntityWhenPossible(T entity) {
        var removal = new DeferredOperation<>(() -> {
            removeEntity(entity);
            return entity;
        });
        if (!this.deferOperations)
            removal.run();
        else
            toBePerformed.add(removal);
        return removal;
    }

    private <T extends Entity> void removeEntity(T entity) throws ConstraintViolationException {
        if (this.deferOperations)
            throw new ConstraintViolationException(ENTITIES_MODIFIED_ON_ADVANCED);

        if (entity instanceof Collidable c)
            collidables.remove(c);

        if (entity instanceof Actor a)
            actors.remove(a);

        if (entity instanceof EnemyTank e)
            enemies.remove(e);

        if (entity instanceof PlayerTank player) {
            //queuedActions.put(player, null);
            registerEntityWhenPossible(new DestroyedTank(entity.getPosition()));
            activateGameEvent(GameEvent.TANK_DESTROYED);
            this.livingPlayers--;
        }

        if (entity instanceof Bullet bullet && bullet.shooter instanceof PlayerTank player) {
            playerBullets.put(player, null);
        }

        entities.remove(entity);
    }

    public void advance(double deltaTime) {
        // TODO spawn enemies
        spawning(deltaTime);

        this.deferOperations = true;
        for (Actor actor : actors)
            actor.getAct().play(this, deltaTime);
        this.deferOperations = false;

        while (!toBePerformed.isEmpty())
            toBePerformed.poll().run();

        this.deferOperations = true;
        for (Collidable c1 : collidables)
            for (Collidable c2 : collidables) {
                if (c1 == c2)
                    continue;
                if (c1.getCollisionBox().isColliding(c2.getCollisionBox()))
                    // NOTE it would be more efficient to centralize collision filtering
                    // here instead of the CollisionHandlers
                    for (CollisionHandler<?, ?> collisionHandler : collisionHandlers)
                        collisionHandler.handleCollision(c1, c2);
            }
        this.deferOperations = false;

        while (!toBePerformed.isEmpty())
            toBePerformed.poll().run();

        for (var actions : queuedActions.values())
            if (actions != null)
                actions.clear();
    }

    private void validateConstraints(Entity entity) throws ConstraintViolationException {
        if (entity instanceof Bullet bullet) {
            if (bullet.shooter instanceof PlayerTank shooter) {
                boolean isBulletPresent = playerBullets.get(shooter) != null;
                if (isBulletPresent)
                    throw new ConstraintViolationException(PLAYER_SHOT_TWICE);
                playerBullets.put(shooter, bullet);
            }
        }
    }

    List<EnemyTank> getEnemies() {
        return Collections.unmodifiableList(enemies);
    }
    public List<Entity> getEntities() {
        return Collections.unmodifiableList(entities);
    }

    public void submitPlayerAction(PlayerTank player, PlayerAction action) throws  ConstraintViolationException {
        if (!queuedActions.containsKey(player))
            throw new RuntimeException("Unregistered PlayerTank");

        var actions = queuedActions.get(player);
        if (actions != null)
            actions.add(action);
        else throw new ConstraintViolationException(DEAD_PLAYER_PERFORMED_ACTION);
    }

    SequencedSet<PlayerAction> getPlayerActions(PlayerTank playerTank) {
        if (!queuedActions.containsKey(playerTank))
            throw new RuntimeException("Unregistered PlayerTank");

        var actions = queuedActions.get(playerTank);
        if (actions == null)
            return NO_ACTIONS;

        return Collections.unmodifiableSequencedSet(actions);
    }


    private void gameOver() {
       this.baseIsAlive = false;
    }

    public void limitCollisionBox(CollisionBox box) {

        int clampedX = Math.max(0, Math.min(box.position.x(), this.width - box.width));
        int clampedY = Math.max(0, Math.min(box.position.y(), this.height - box.height));
        box.position = new Position(clampedX, clampedY);
    }


    public void startSpawning(int maxSpawns, double durationSeconds, double spawnIntervalSecs) {
        if (maxSpawns <= 0 || durationSeconds <= 0) return;
        this.spawnRemaining = maxSpawns;
        this.spawnTimeLeft = durationSeconds;
        this.spawnInterval = spawnIntervalSecs;
        this.spawnCooldown = 0.0;
    }
    private void spawning(double deltaTime) {

        spawnTimeLeft -= deltaTime;
        spawnCooldown -= deltaTime;

        if (spawnTimeLeft <= 0) {
            return;
        }
        // si el cooldown llegó a 0intentamos spawnear
        while (spawnCooldown <= 0  && spawnRemaining > 0) {
            boolean spawned = attemptSpawnEnemyAtTop();
            if (spawned) {
                spawnRemaining--;
            }
            spawnCooldown += spawnInterval;
        }
    }
    // metodo para intentar colocar un enemigo en la parte superior del mapa. devuelve true si lo logra
    private boolean attemptSpawnEnemyAtTop() {

        // intentos para encontrar una posicion valida, puse 8 para probar xD
        int TOP_SPAWN_TRIES = 8;
        for (int t = 0; t < TOP_SPAWN_TRIES; t++) {
            int spawnX = rng.nextInt(Math.max(1, this.width - 20));
            int spawnY = rng.nextInt(20);
            Position pos = new Position(spawnX, spawnY);

            EnemyTank enemy = createRandomEnemy(pos);
            boolean collides = false;
            CollisionBox cb = enemy.getCollisionBox();
            for (Collidable other : collidables) {
                if (other == enemy) continue;
                if (cb.isColliding(other.getCollisionBox())) {
                    collides = true;
                    break;
                }
            }

            if (collides) {
                continue;
            }
            registerEntity(enemy);
            return true;
        }
        return false;
    }


    private EnemyTank createRandomEnemy(Position pos) {
        double r = rng.nextDouble();
        if (r < 0.50) return new BasicEnemyTank(pos);
        if (r < 0.80) return new FastEnemyTank(pos);
        if (r < 0.95) return new ArmoredEnemyTank(pos);
        return new PowerfulEnemyTank(pos);
    }

    public boolean isDefeat(){
        return !baseIsAlive || livingPlayers <= 0;
    }
    public boolean isLevelCleared(){
        return this.enemies.isEmpty() && this.spawnRemaining <= 0;
    }
    public void notifyLevelCleared() { this.gainedLevels++; }
    public boolean isWin(){
        return this.gainedLevels >= 3;
    }
    //reseteamos el mundo. para el siguiente nivel
    public void reset(){
        this.entities.clear();
        this.actors.clear();
        this.collidables.clear();
        this.spawnRemaining = MAX_SPAWN_QUANTITY;
        this.spawnTimeLeft = MAX_TIME_SPAWN;
        this.spawnInterval = MAX_SPAWN_INTERVAL;
        this.livingPlayers = 0;
    }
}
