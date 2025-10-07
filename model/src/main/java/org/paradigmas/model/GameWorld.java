package org.paradigmas.model;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Consumer;

import static org.paradigmas.model.ConstraintViolationException.Constraint.*;


/**
 * Central game state manager.
 *
 * <p>{@code GameWorld} is responsible for loading stages (levels), advancing the simulation,
 * handling collisions between entities, forwarding player actions and firing
 * {@link GameEvent}s to listeners. It encapsulates the main game loop operations and
 * enforces several constraints (via {@link ConstraintViolationException}).</p>
 *
 */
@NotNullByDefault
public class GameWorld {
    /*
      Most mutation of game entities is performed through registerEntity
      and removeEntity, and some operations may be deferred while the
      world is being advanced to avoid concurrent modification.
     */

    /**
     * Fallback empty set
     */
    private static final SequencedSet<PlayerAction> NO_ACTIONS = Collections.unmodifiableSequencedSet(new LinkedHashSet<>());
    private static final List<String> STAGES = List.of(
            "Lake.xml",
            "Forest.xml",
            "Maze.xml"
    );

    private static final Random RNG = new Random();

    /**
     * The {@code SequenceSet<PlayerAction>} iterates in insertion order.
     */
    private final Map<PlayerTank, @Nullable SequencedSet<PlayerAction>> queuedActions;
    private final List<Consumer<GameEvent>> eventListeners;
    private final Queue<DeferredOperation<? extends Entity>> toBePerformed;
    private final int maxPlayers;


    private Stage currentStage;
    private int stageIndex;
    private boolean deferOperations;

    /**
     * Construct a new game.
     *
     * @param maxPlayers the maximum amount of players allowed on the world at once
     * @throws LevelParsingException if an error occurs during level creation
     */
    public GameWorld(int maxPlayers) throws LevelParsingException {
        this.maxPlayers = maxPlayers;
        this.stageIndex = 0;
        this.deferOperations = false;
        eventListeners = new ArrayList<>();
        toBePerformed = new ArrayDeque<>();
        queuedActions = new HashMap<>();
        loadStage(stageIndex);
    }

    private void loadStage(int stageIndex) throws LevelParsingException {
        var stageEntities = LevelParser.parseLevel(STAGES.get(stageIndex));
        this.currentStage = new Stage();
        for (var entity : stageEntities)
            try {
                this.registerEntity(entity);
            } catch (ConstraintViolationException e) {
                if (e.cause == TOO_MANY_PLAYERS)
                    continue;
                throw new LevelParsingException(e);
            }
    }

    void fire(GameEvent gameEvent) {
        for (var listener : eventListeners)
            listener.accept(gameEvent);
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

    <T extends Entity> void registerEntity(T entity) throws ConstraintViolationException {
        if (this.deferOperations)
            throw new ConstraintViolationException(ENTITIES_MODIFIED_ON_ADVANCED);

        entity.accept(new EntityVisitor() {
            @Override
            public void visit(PlayerTank playerTank) {
                if (currentStage.players.size() == maxPlayers)
                    throw new ConstraintViolationException(TOO_MANY_PLAYERS);
                visit((Tank) playerTank);
                queuedActions.put(playerTank, new LinkedHashSet<>());
                currentStage.players.add(playerTank);
                currentStage.playerBullets.put(playerTank, null);
                currentStage.alivePlayers++;
            }

            @Override
            public void visit(Tank tank) {
                tank.getKillable().onDeath(() -> {
                    registerEntityWhenPossible(new DestroyedTank(tank.getPosition()));
                });
            }

            @Override
            public void visit(EnemyTank enemyTank) {
                visit((Tank) enemyTank);
                enemyTank.getKillable().onDeath(() -> {
                    fire(GameEvent.TANK_DESTROYED);
                    spawnPowerup();
                });
                currentStage.enemies.add(enemyTank);
            }

            @Override
            public void visit(Tile tile) {
                currentStage.tiles.add(tile);
            }

            @Override
            public void visit(Powerup up) {
                if (currentStage.isPowerupPresent())
                    throw new ConstraintViolationException(MULTIPLE_POWERUPS);
                currentStage.powerup = up;
            }

            @Override
            public void visit(Bullet bullet) {
                bullet.shooter.accept(new EntityVisitor() {
                    @Override
                    public void visit(PlayerTank playerTank) {
                        if (currentStage.hasBulletShotBy(playerTank))
                            throw new ConstraintViolationException(PLAYER_SHOT_TWICE);
                        currentStage.playerBullets.put(playerTank, bullet);
                    }
                });
            }

            @Override
            public void visit(BrickTile brickTile) {
                visit((Tile) brickTile);
                brickTile.getKillable().onDeath(() -> {
                    fire(GameEvent.BRICK_DESTROYED);
                });
            }

            @Override
            public void visit(CoreTile coreTile) {
                visit((Tile) coreTile);
                coreTile.getEphemeral().onDeath(() -> {
                    currentStage.coreDestroyed = true;
                    fire(GameEvent.BASE_DESTROYED);
                });
            }
        });

        entity.accept(new TraitVisitor() {
            @Override
            public void visit(Collidable collidable) {
                currentStage.collidables.add(collidable);
            }

            @Override
            public void visit(Actor actor) {
                currentStage.actors.add(actor);
            }

            @Override
            public void visit(Ephemeral ephemeral) {
                ephemeral.getEphemeral().onDeath(() -> removeEntityWhenPossible(entity));
            }
        });

        currentStage.entities.add(entity);
    }

    @Contract(pure = true)
    boolean isBoxInBounds(final CollisionBox box) {
        return (box.position.x() >= 0 &&
                box.position.y() >= 0 &&
                box.position.x() <= getWidth() - box.width &&
                box.position.y() <= getHeight() - box.height);
    }

    private <T extends Entity> DeferredOperation<T> removeEntityWhenPossible(T entity) {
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

        entity.accept(new EntityVisitor() {
            @Override
            public void visit(PlayerTank playerTank) {
                queuedActions.put(playerTank, null);
                currentStage.alivePlayers--;
            }

            @Override
            public void visit(EnemyTank enemyTank) {
                currentStage.enemies.remove(enemyTank);
            }

            @Override
            public void visit(Tile tile) {
                currentStage.tiles.remove(tile);
            }

            @Override
            public void visit(Powerup up) {
                currentStage.powerup = null;
            }

            @Override
            public void visit(Bullet bullet) {
                bullet.shooter.accept(new EntityVisitor() {
                    @Override
                    public void visit(PlayerTank playerTank) {
                        currentStage.playerBullets.put(playerTank, null);
                    }
                });
            }
        });

        entity.accept(new TraitVisitor() {
            @Override
            public void visit(Collidable collidable) {
                currentStage.collidables.remove(collidable);
            }

            @Override
            public void visit(Actor actor) {
                currentStage.actors.remove(actor);
            }
        });

        currentStage.entities.remove(entity);
    }

    /**
     * Advance the game simulation by {@code deltaTime}. This method:
     *
     * @param deltaTime time elapsed since the last update (seconds)
     */
    public void advance(double deltaTime) {
        if (isGameWon() || isGameLost())
            return;

        if (currentStage.isCleared())
            nextStage();

        attemptToSpawnEnemy(deltaTime);

        this.deferOperations = true;
        for (Actor actor : currentStage.actors)
            actor.getAct().play(this, deltaTime);
        this.deferOperations = false;
        this.performDeferred();

        this.deferOperations = true;
        for (Collidable c1 : currentStage.collidables)
            for (Collidable c2 : currentStage.collidables) {
                if (c1 == c2)
                    continue;
                if (c1.getCollisionBox().isColliding(c2.getCollisionBox())) {
                    c1.collideWith(this, c2);
                    c2.collideWith(this, c1);
                }
            }
        this.deferOperations = false;
        this.performDeferred();

        for (var actions : queuedActions.values())
            if (actions != null)
                actions.clear();
    }

    /**
     * Registers a callback that will be invoked when a {@link GameEvent} occurs.
     */
    public void addGameEventListener(Consumer<GameEvent> listener) {
        eventListeners.add(listener);
    }

    /**
     * Informs the world that the specified player performed a {@link PlayerAction}
     *
     * @param player the player that performed the action
     * @param action the action that was performed
     * @throws ConstraintViolationException when the action would violate a game constraint
     * @throws IllegalArgumentException     when the player received is not registered to the world
     */
    public void submitPlayerAction(PlayerTank player, PlayerAction action) throws ConstraintViolationException, IllegalArgumentException {
        if (!queuedActions.containsKey(player))
            throw new IllegalArgumentException("Unregistered PlayerTank");

        var actions = queuedActions.get(player);
        if (actions != null)
            actions.add(action);
        else throw new ConstraintViolationException(DEAD_PLAYER_PERFORMED_ACTION);
    }

    SequencedSet<PlayerAction> getPlayerActions(PlayerTank playerTank) throws IllegalArgumentException {
        if (!queuedActions.containsKey(playerTank))
            throw new IllegalArgumentException("Unregistered PlayerTank");

        var actions = queuedActions.get(playerTank);
        if (actions == null)
            return NO_ACTIONS;

        return Collections.unmodifiableSequencedSet(actions);
    }

    /**
     * @return the integer id of the specified player
     * @throws IllegalArgumentException if the player received is not registered to the world
     */
    public int getPlayerId(PlayerTank playerTank) throws IllegalArgumentException {
        int index = currentStage.players.indexOf(playerTank);
        if (index == -1)
            throw new IllegalArgumentException("Unregistered PlayerTank");
        return index;
    }

    /**
     * @return the player the id refers to
     * @throws IllegalArgumentException if the id received does not correspond to any players
     */
    public PlayerTank getPlayerById(int id) throws IllegalArgumentException {
        try {
            return currentStage.players.get(id);
        } catch (IndexOutOfBoundsException e) {
            throw new IllegalArgumentException("Unregistered player id.");
        }
    }

    /**
     * Constrain a collision box to the stage bounds and return the clamped position.
     *
     * @param box the collision box to clamp
     * @return a {@link Position} representing the clamped box position
     */
    Position clampBoxToBounds(CollisionBox box) {
        return currentStage.clampBoxToBounds(box);
    }

    public int getWidth() {
        return currentStage.WIDTH;
    }

    public int getHeight() {
        return currentStage.HEIGHT;
    }

    /**
     * @return an unmodifiable view of the entities of the world
     */
    public List<Entity> getEntities() {
        return Collections.unmodifiableList(currentStage.entities);
    }

    public boolean isGameWon() {
        return stageIndex == STAGES.size();
    }

    public boolean isGameLost() {
        return currentStage.areAllPlayersDead() || currentStage.isCoreDestroyed();
    }

    private void nextStage() {
        this.stageIndex++;
        if (isGameWon())
            return;
        toBePerformed.clear();
        queuedActions.clear();
        try {
            loadStage(stageIndex);
        } catch (LevelParsingException e) {
            throw new RuntimeException(e);
        }
    }

    private void performDeferred() {
        while (!toBePerformed.isEmpty())
            toBePerformed.poll().run();
    }

    /**
     * Attempts to spawn a new {@link EnemyTank} according internal
     * spawn timers and remaining spawn budget. If an enemy is spawned, it is
     * automatically registered to the world.
     *
     * @param deltaTime time elapsed since the last update (seconds)
     */
    private void attemptToSpawnEnemy(double deltaTime) {
        if (currentStage.spawnTimeLeft <= 0)
            return;

        currentStage.spawnTimeLeft -= deltaTime;
        currentStage.spawnCountdown -= deltaTime;

        if (currentStage.spawnCountdown > 0 || currentStage.spawnsRemaining <= 0)
            return;

        currentStage.spawnCountdown = currentStage.spawnCooldown;
        var pos = currentStage.findValidPosition(Position.ZERO, new Position(currentStage.WIDTH, 20 * 3));
        if (pos == null)
            return;
        var enemy = EnemyTank.createRandomEnemyTank(pos);
        registerEntityWhenPossible(enemy);
        currentStage.spawnsRemaining--;
    }


    private void spawnPowerup() {
        if (currentStage.isPowerupPresent())
            return;

        boolean shouldSpawnPowerup = RNG.nextDouble() < 0.8;
        if (!shouldSpawnPowerup)
            return;

        int choose = RNG.nextInt(3);
        Powerup p;
        Position spawnPos = currentStage.findValidPosition();
        switch (choose) {
            case 0 -> p = new PowerupGrenade(spawnPos);
            case 1 -> p = new PowerupHelmet(spawnPos);
            default -> p = new PowerupStar(spawnPos);
        }
        registerEntityWhenPossible(p).ignoreFailure();
    }

    /**
     * @return an unmodifiable view of the enemies alive in the world
     */
    List<EnemyTank> getEnemies() {
        return Collections.unmodifiableList(currentStage.enemies);
    }
}
