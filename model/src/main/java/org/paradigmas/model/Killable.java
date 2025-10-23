package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;

/**
 * That which may be killed.
 *
 * @see Component#takeDamage(int)
 */
@NotNullByDefault
public interface Killable extends Ephemeral {
    Component getKillable();

    @Override
    default Ephemeral.Component getEphemeral() {
        return getKillable();
    }

    class Component extends Ephemeral.Component {
        private int hp;

        Component(int hp) {
            this.hp = hp;
        }

        int getHp() {
            return hp;
        }

        boolean takeDamage(int damage) {
            hp -= damage;
            boolean dead = hp <= 0;
            if (dead)
                notifyDeath();
            return dead;
        }
    }
}
