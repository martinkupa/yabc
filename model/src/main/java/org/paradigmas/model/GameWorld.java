package org.paradigmas.model;

import java.util.*;
import java.util.function.Consumer;

import static org.paradigmas.model.ConstraintViolationException.Constraint.*;

public class GameWorld {
    private static final SequencedSet<PlayerAction> NO_ACTIONS = Collections.unmodifiableSequencedSet(new LinkedHashSet<>());
    private static final List<String> STAGES = List.of(
            "Lake.xml",
            "Forest.xml",
            "Maze.xml"
    );

    private static final Random RNG = new Random();

    private final List<CollisionHandler<?, ?>> collisionHandlers;

    /** The {@code SequenceSet<PlayerAction>} iterates in insertion order. */
    private final Map<PlayerTank, SequencedSet<PlayerAction>> queuedActions;
    private final List<Consumer<GameEvent>> eventListeners;
    private final Queue<DeferredOperation<? extends Entity>> toBePerformed;

    private Stage currentStage;
    private int stageIndex;
    private final int playerCount;
    private boolean deferOperations;

    public GameWorld(int playerCount) throws LevelParsingException {
        this.stageIndex = 0;
        this.playerCount = playerCount;
        this.deferOperations = false;
        eventListeners = new ArrayList<>();
        toBePerformed = new ArrayDeque<>();
        queuedActions = new HashMap<>();
        collisionHandlers = List.of(
                new CollisionHandler<>(Bullet.class, Bullet.class){
                    @Override
                    protected void onCollision(Bullet bullet1, Bullet bullet2) {
                        bullet1.getEphemeral().notifyDeath();
                        bullet2.getEphemeral().notifyDeath();
                    }
                },

                new CollisionHandler<>(Tank.class, Bullet.class){
                    @Override
                    protected void onCollision(Tank tank, Bullet bullet) {
                        if (bullet.shooter != tank)
                            bullet.getEphemeral().notifyDeath();
                    }
                },

                new CollisionHandler<>(PlayerTank.class, Bullet.class) {
                    @Override
                    protected void onCollision(PlayerTank player, Bullet bullet) {
                        if (bullet.shooter instanceof PlayerTank && bullet.shooter != player)
                            player.applyEffect(PlayerEffect.STUNNED);
                        else if (bullet.shooter instanceof EnemyTank)
                            player.getKillable().takeDamage(bullet.damage);
                    }
                },

                new CollisionHandler<>(EnemyTank.class, Bullet.class) {
                    @Override
                    protected void onCollision(EnemyTank enemy, Bullet bullet) {
                        if (bullet.shooter instanceof PlayerTank)
                            enemy.getKillable().takeDamage(bullet.damage);
                    }
                },

                new CollisionHandler<>(Tile.class, Bullet.class) {
                    @Override
                    protected void onCollision(Tile tile, Bullet bullet) {
                        if (tile instanceof WaterTile || tile instanceof ForestTile)
                            return;

                        if (tile instanceof Killable killableTile) {
                            boolean died = killableTile.getKillable().takeDamage(bullet.damage);
                            if (died) {
                                if (tile instanceof BrickTile) {
                                    GameWorld.this.fire(GameEvent.BRICK_DESTROYED);
                                } else if (tile instanceof CoreTile) {
                                    GameWorld.this.fire(GameEvent.BASE_DESTROYED);
                                }
                            }
                        } else {
                            if (tile instanceof SteelTile) {
                                GameWorld.this.fire(GameEvent.STEEL_HIT);
                            }
                        }
                        bullet.getEphemeral().notifyDeath();
                    }
                },

                new CollisionHandler<>(PlayerTank.class, Powerup.class) {
                    @Override
                    protected void onCollision(PlayerTank player, Powerup powerup) {
                        powerup.getConsumption().consumedBy(player);
                    }
                },


                new CollisionHandler<>(Tank.class, Tank.class) {
                    @Override
                    protected void onCollision(Tank tank1, Tank tank2) {
                        var direction = Tank.findDisplacementDirection(tank1, tank2);
                        var displacements = CollisionBox.computeDisplacements(tank1.getCollisionBox(), tank2.getCollisionBox(), direction);
                        tank1.getCollisionBox().position = tank1.getPosition().add(displacements[0]);
                        tank2.getCollisionBox().position = tank2.getPosition().add(displacements[1]);
                    }
                },

                new CollisionHandler<>(Tank.class, Tile.class) {
                    @Override
                    protected void onCollision(Tank tank, Tile tile) {
                        if (tile instanceof ForestTile)
                            return;

                        tank.getCollisionBox().displaceIfOverlapping(tile.getCollisionBox());
                    }
                }
        );
        loadStage(stageIndex);
    }

    private void loadStage(int stageIndex) throws LevelParsingException {
        var stageEntities = LevelParser.parseLevel(STAGES.get(stageIndex));
        this.currentStage = new Stage();
        int players = 0;
        for (var entity : stageEntities) {
            if (entity instanceof PlayerTank) {
                if (players >= playerCount)
                    continue;
                players++;
            }
            this.registerEntity(entity);
        }
    }

    void fire(GameEvent gameEvent) {
        for (var listener : eventListeners) {
            listener.accept(gameEvent);
        }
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
    <T extends Entity> void registerEntity(T entity) throws ConstraintViolationException {
        if (this.deferOperations)
            throw new ConstraintViolationException(ENTITIES_MODIFIED_ON_ADVANCED);

        validateConstraints(entity);

        if (entity instanceof Ephemeral e)
            e.getEphemeral().onDeath(() -> removeEntityWhenPossible(entity));

        if (entity instanceof EnemyTank e) {
            e.getKillable().onDeath(() -> {
                registerEntityWhenPossible(new DestroyedTank(e.getPosition()));
                this.fire(GameEvent.TANK_DESTROYED);
                spawnPowerup();
            });
        }

        if (entity instanceof PlayerTank player)
            queuedActions.put(player, new LinkedHashSet<>());

        currentStage.add(entity);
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

        if (entity instanceof PlayerTank player) {
            queuedActions.put(player, null);
            registerEntityWhenPossible(new DestroyedTank(entity.getPosition()));
            this.fire(GameEvent.TANK_DESTROYED);
        }

        currentStage.remove(entity);
    }

    private void validateConstraints(Entity entity) throws ConstraintViolationException {
        if (entity instanceof Bullet bullet) {
            if (bullet.shooter instanceof PlayerTank shooter) {
                if (currentStage.hasBulletShotBy(shooter))
                    throw new ConstraintViolationException(PLAYER_SHOT_TWICE);
            }
        }
    }

    public void advance(double deltaTime) {
        if (isGameWon() || isGameLost())
            return;

        // FIXME outofbounds, update stageindex elsewhere
        if (currentStage.isCleared())
            nextStage();

        EnemyTank newEnemy = currentStage.spawning(deltaTime);
        if (newEnemy != null)
            registerEntity(newEnemy);

        this.deferOperations = true;
        for (Actor actor : currentStage.getActors())
            actor.getAct().play(this, deltaTime);
        this.deferOperations = false;
        this.performDeferred();

        this.deferOperations = true;
        for (Collidable c1 : currentStage.getCollidables())
            for (Collidable c2 : currentStage.getCollidables()) {
                if (c1 == c2)
                    continue;
                if (c1.getCollisionBox().isColliding(c2.getCollisionBox()))
                    // NOTE it would be more efficient to centralize collision filtering
                    // here instead of the CollisionHandlers
                    collisionHandlers.forEach(handler -> handler.handleCollision(c1, c2));
            }
        this.deferOperations = false;
        this.performDeferred();

        for (var actions : queuedActions.values())
            if (actions != null)
                actions.clear();
    }

    public void addGameEventListener(Consumer<GameEvent> listener) {
        eventListeners.add(listener);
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

    public int getPlayerId(PlayerTank playerTank) {
        int index = currentStage.getPlayers().indexOf(playerTank);
        if (index == -1)
            throw new RuntimeException("Unregistered PlayerTank");
        return index;
    }

    public PlayerTank getPlayerById(int id) {
        try {
            return currentStage.getPlayers().get(id);
        } catch (IndexOutOfBoundsException e) {
            return null;
        }
    }

    Position clampBoxToBounds(CollisionBox box) {
        return currentStage.clampBoxToBounds(box);
    }

    public int getWidth() {
        return currentStage.WIDTH;
    }

    public int getHeight() {
        return currentStage.HEIGHT;
    }


    public List<Entity> getEntities() {
        return currentStage.getEntities();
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

    private void spawnPowerup() {
        if (currentStage.powerupPresent())
            return;

        boolean shouldSpawnPowerup = RNG.nextDouble() < 0.8;
        if (!shouldSpawnPowerup)
            return;

        // elegir powerup aleatorio entre los 3 obligatorios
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

    List<EnemyTank> getEnemies() {
        return currentStage.getEnemies();
    }
}
