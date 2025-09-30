package org.paradigmas.model;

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
    public Consumption getConsumption() {
        return consumption;
    }
}
