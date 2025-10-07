package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;

/**
 * When consumed, it applies {@link PlayerEffect#INVINCIBILITY} to the player.
 */
@NotNullByDefault
public class PowerupHelmet extends Powerup {
    private final Consumption consumption;

    PowerupHelmet(Position position) {
        super(position);
        this.consumption = new Consumption() {
            @Override
            void consumedBy(PlayerTank playerTank) {
                playerTank.applyEffect(PlayerEffect.INVINCIBILITY);
                super.consumedBy(playerTank);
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
    public void accept(EntityVisitor visitor) {
        visitor.visit(this);
    }
}
