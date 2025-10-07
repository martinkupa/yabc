package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;

/**
 * When consumed, it applies {@link PlayerEffect#OVERKILL} to the player.
 */
@NotNullByDefault
public class PowerupStar extends Powerup {

    private final Consumption consumption;

    PowerupStar(Position position) {
        super(position);
        this.consumption = new Consumption() {
            @Override
            void consumedBy(PlayerTank playerTank) {
                super.consumedBy(playerTank);
                playerTank.applyEffect(PlayerEffect.OVERKILL);
                PowerupStar.this.getEphemeral().notifyDeath();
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
