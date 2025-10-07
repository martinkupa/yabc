package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;

/**
 * Base class for all terrain tiles in the game world.
 */
@NotNullByDefault
public abstract class Tile extends Entity implements Collidable {

    private final CollisionBox hitbox;

    Tile(Position initialPosition, int width, int height) {
        this.hitbox = new CollisionBox(initialPosition, width, height);
    }

    @Override
    public CollisionBox getCollisionBox() {
        return hitbox;
    }

    @Override
    public Position getPosition() {
        return getCollisionBox().position;
    }

    @Override
    public void accept(EntityVisitor visitor) {
        visitor.visit(this);
    }

    @Override
    public void accept(TraitVisitor visitor) {
        visitor.visit(this);
    }
}
