package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;

/**
 * Indestructible terrain.
 */
@NotNullByDefault
public class SteelTile extends Tile {
    SteelTile(Position position) {
        super(position, 20, 20);
    }

    @Override
    public void collideWith(GameWorld world, Collidable collidable) {
        collidable.collideWith(world, this);
    }

    @Override
    public void collideWith(GameWorld world, Bullet bullet) {
        world.fire(GameEvent.STEEL_HIT);
    }

    @Override
    public void accept(EntityVisitor visitor) {
        visitor.visit(this);
    }
}
