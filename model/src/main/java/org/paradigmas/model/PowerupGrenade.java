package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;

/**
 * When consumed, it kills all enemies on the map on its next act.
 */
@NotNullByDefault
public class PowerupGrenade extends Powerup implements Actor {
    private final Consumption consumption;
    private final Act act;
    private boolean primed;

    PowerupGrenade(Position initialPosition) {
        super(initialPosition);
        this.primed = false;

        this.act = new Act() {
            @Override
            void play(GameWorld world, double deltaTime) {
                if (primed) {
                    for (EnemyTank e : world.getEnemies())
                        e.getEphemeral().notifyDeath();
                    PowerupGrenade.this.getEphemeral().notifyDeath();
                }
            }
        };

        this.consumption = new Consumption() {
            @Override
            void consumedBy(PlayerTank playerTank) {
                PowerupGrenade.this.primed = true;
            }
        };
    }

    @Override
    public void collideWith(GameWorld world, Collidable collidable) {
        collidable.collideWith(world, this);
    }

    @Override
    public Consumption getConsumption() {
        return consumption;
    }

    @Override
    public Act getAct() {
        return this.act;
    }

    @Override
    public void accept(EntityVisitor visitor) {
        visitor.visit(this);
    }

    @Override
    public void accept(TraitVisitor visitor) {
        visitor.visit((Actor) this);
        visitor.visit((Collidable) this);
        visitor.visit((Ephemeral) this);
    }
}
