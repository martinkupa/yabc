package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;

/**
 * That which is consumable by a {@link PlayerTank}.
 *
 * @see Consumption#consumedBy(PlayerTank)
 */
@NotNullByDefault
public interface Consumable extends Ephemeral {

    Consumption getConsumption();

    @Override
    default Component getEphemeral() {
        return getConsumption();
    }

    abstract class Consumption extends Component {

        /**
         * Performs an action in response.
         *
         * @param playerTank the player that consumed the object.
         */
        void consumedBy(PlayerTank playerTank) {
            notifyDeath();
        }
    }
}
