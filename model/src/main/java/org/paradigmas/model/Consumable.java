package org.paradigmas.model;

public interface Consumable extends Ephemeral {

    Consumption getConsumption();

    @Override
    default Component getEphemeral() {
        return getConsumption();
    }

    abstract class Consumption extends Ephemeral.Component {
        void consumedBy(PlayerTank playerTank) {
            notifyDeath();
        }
    }
}
