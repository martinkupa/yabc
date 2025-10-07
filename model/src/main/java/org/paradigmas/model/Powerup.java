package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

/**
 * A {@code Powerup} is a special type of {@link Entity} that's consumed on collision with a player.
 * <p>
 * Each power-up defines its behavior upon consumption, which may include
 * applying effects or performing actions.</p>
 *
 * @see Consumable
 */
@NotNullByDefault
public abstract class Powerup extends Entity implements Consumable, Collidable {
    private final CollisionBox collisionBox;
    @Nullable
    protected Consumption consumption;

    Powerup(Position intialPosition) {
        this.collisionBox = new CollisionBox(intialPosition, 20, 20);
    }

    @Override
    public CollisionBox getCollisionBox() {
        return collisionBox;
    }

    @Override
    public Position getPosition() {
        return getCollisionBox().position;
    }

    @Override
    public void accept(TraitVisitor visitor) {
        visitor.visit((Collidable) this);
        visitor.visit((Ephemeral) this);
    }
}