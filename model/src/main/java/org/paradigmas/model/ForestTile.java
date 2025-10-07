package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;

@NotNullByDefault
public class ForestTile extends Tile {
    ForestTile(Position position) {
        super(position, 20, 20);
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
