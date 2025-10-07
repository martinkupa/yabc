package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;

/**
 * Represents an enemy tank with autonomous behavior.
 * <p>
 * Enemy tanks move randomly, shoot at intervals, and can become stuck.
 * Specific enemy types (Basic, Fast, Armored, Powerful) define their stats.
 */
@NotNullByDefault
public abstract class EnemyTank extends Tank implements Actor {
    protected final int bulletDamage;
    private final Act act;
    protected double fireRate;
    protected double timeAction;
    private double shootColdown;
    private Position lastPosition;
    private double stuckTime;
    EnemyTank(Position initialPosition, double fireRate, int maxHp, double speed) {
        super(initialPosition, 20, 20, speed);
        this.lastPosition = initialPosition;
        this.fireRate = fireRate;
        this.shootColdown = fireRate;
        this.bulletDamage = 1;
        this.timeAction = 1 + Math.random() * 5;
        this.stuckTime = 0;
        this.setFacing(Facing.getRandomFacing());
        super.killable = new Component(maxHp);
        this.act = createAct();
    }

    static EnemyTank createRandomEnemyTank(Position initialPosition) {
        var r = Math.random();
        if (r < 0.50) return new Basic(initialPosition);
        if (r < 0.80) return new Fast(initialPosition);
        if (r < 0.95) return new Armored(initialPosition);
        return new Powerful(initialPosition);
    }

    private Act createAct() {
        return new Act() {
            @Override
            void play(GameWorld world, double deltaTime) {
                timeAction -= deltaTime;
                EnemyTank.this.shootColdown -= deltaTime;
                if (timeAction <= 0 || stuckTime > 2) {
                    timeAction = 1 + Math.random() * 5;
                    setFacing(Facing.getRandomFacing());
                }

                getCollisionBox().position = getPosition().add(getFacing().direction.scale(speed * deltaTime));
                getCollisionBox().position = world.clampBoxToBounds(getCollisionBox());

                Position current = EnemyTank.this.getPosition();
                if (current.equals(lastPosition))
                    stuckTime += deltaTime;
                else
                    stuckTime = 0;
                lastPosition = current;

                if (EnemyTank.this.shootColdown <= 0) {
                    var bullet = createBullet(bulletDamage);
                    world.registerEntityWhenPossible(bullet).ignoreFailure();
                    EnemyTank.this.shootColdown = EnemyTank.this.fireRate;
                }
            }
        };
    }

    private Bullet createBullet(int damage) {
        return new Bullet(this, getFacing(), damage) {
            @Override
            public void collideWith(GameWorld world, EnemyTank enemyTank) {
                if (enemyTank == EnemyTank.this)
                    return;
                collideWith(world, (Collidable) enemyTank);
                this.getEphemeral().notifyDeath();
            }
        };
    }

    @Override
    public Act getAct() {
        return act;
    }

    @Override
    public Component getKillable() {
        return killable;
    }

    @Override
    public void accept(TraitVisitor visitor) {
        super.accept(visitor);
        visitor.visit((Actor) this);
    }

    public static class Basic extends EnemyTank {
        Basic(Position initialPosition) {
            super(initialPosition, 1.0, 1, 200);
        }

        @Override
        public void collideWith(GameWorld world, Collidable collidable) {
            collidable.collideWith(world, this);
        }

        @Override
        public void accept(EntityVisitor visitor) {
            visitor.visit(this);
        }
    }

    public static class Armored extends EnemyTank {
        Armored(Position initialPosition) {
            super(initialPosition, 1.0, 3, 200);
        }

        @Override
        public void collideWith(GameWorld world, Collidable collidable) {
            collidable.collideWith(world, this);
        }

        @Override
        public void accept(EntityVisitor visitor) {
            visitor.visit(this);
        }
    }

    public static class Fast extends EnemyTank {
        Fast(Position initialPosition) {
            super(initialPosition, 1.0, 2, 300.0);
        }

        @Override
        public void collideWith(GameWorld world, Collidable collidable) {
            collidable.collideWith(world, this);
        }

        @Override
        public void accept(EntityVisitor visitor) {
            visitor.visit(this);
        }
    }

    public static class Powerful extends EnemyTank {
        Powerful(Position initialPosition) {
            super(initialPosition, 1 / 2f, 2, 200);
        }

        @Override
        public void collideWith(GameWorld world, Collidable collidable) {
            collidable.collideWith(world, this);
        }

        @Override
        public void accept(EntityVisitor visitor) {
            visitor.visit(this);
        }
    }
}
