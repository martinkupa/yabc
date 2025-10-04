package org.paradigmas.model;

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
    public Consumption getConsumption() {
        return consumption;
    }
}
