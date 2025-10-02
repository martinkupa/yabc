package org.paradigmas.model;

public class PowerupGrenade extends Powerup implements Actor {
    private boolean primed;
    private final Consumption consumption;
    private final Act act;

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
                    // FIXME this.notifyDeath called twice due to timer running out in parent implementation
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
    public Consumption getConsumption() {
        return consumption;
    }

    @Override
    public Act getAct() {
        return this.act;
    }
}
