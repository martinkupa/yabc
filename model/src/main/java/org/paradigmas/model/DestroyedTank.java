package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;

@NotNullByDefault
public class DestroyedTank extends Tile {
    DestroyedTank(Position initialPosition) {
        super(initialPosition, 20, 20);
    }

    @Override
    public void collideWith(GameWorld world, Collidable collidable) {
        collidable.collideWith(world, this);
    }

    @Override
    public void accept(EntityVisitor visitor) {
        visitor.visit(this);
    }
}
