package org.paradigmas.model;

public class PowerupGrenade extends Powerup {
    private boolean primed;
    private final Consumption consumption;

    PowerupGrenade(Position initialPosition) {
        super(initialPosition);
        this.primed = false;

        final Act parentAct = this.act;
        this.act = new Act() {
            @Override
            void play(GameWorld world, double deltaTime) {
                parentAct.play(world, deltaTime);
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
}
