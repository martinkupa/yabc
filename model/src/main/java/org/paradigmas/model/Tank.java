package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

/**
 * Base class for all tanks in the game.
 */
@NotNullByDefault
public abstract class Tank extends Entity implements Killable, Collidable {
    protected final double speed;
    private final CollisionBox collisionBox;
    @Nullable
    protected Component killable;
    private Facing facing;

    Tank(Position initialPosition, int width, int height, double speed) {
        this.collisionBox = new CollisionBox(initialPosition, width, height);
        this.facing = Facing.DOWN;
        this.speed = speed;
    }

    static CollisionBox.DisplacementDirection findDisplacementDirection(Tank tank1, Tank tank2) {
        boolean tank1Horizontal = tank1.getFacing() == Facing.LEFT || tank1.getFacing() == Facing.RIGHT;
        boolean tank2Horizontal = tank2.getFacing() == Facing.LEFT || tank2.getFacing() == Facing.RIGHT;

        boolean tank1Vertical = tank1.getFacing() == Facing.UP || tank1.getFacing() == Facing.DOWN;
        boolean tank2Vertical = tank2.getFacing() == Facing.UP || tank2.getFacing() == Facing.DOWN;

        if (tank1Horizontal && tank2Horizontal)
            return CollisionBox.DisplacementDirection.HORIZONTAL;
        else if (tank1Vertical && tank2Vertical)
            return CollisionBox.DisplacementDirection.VERTICAL;
        return CollisionBox.DisplacementDirection.SHORTEST;
    }

    @Override
    public CollisionBox getCollisionBox() {
        return collisionBox;
    }

    @Override
    public Position getPosition() {
        return getCollisionBox().position;
    }

    public Facing getFacing() {
        return facing;
    }

    protected void setFacing(Facing facing) {
        this.facing = facing;
    }

    @Override
    public void accept(TraitVisitor visitor) {
        visitor.visit((Collidable) this);
        visitor.visit((Killable) this);
    }

    @Override
    public void collideWith(GameWorld world, Tank other) {
        var direction = Tank.findDisplacementDirection(this, other);
        var displacements = CollisionBox.computeDisplacements(this.getCollisionBox(), other.getCollisionBox(), direction);
        this.getCollisionBox().position = this.getPosition().add(displacements[0].scale(1));
        other.getCollisionBox().position = other.getPosition().add(displacements[1].scale(1));
    }

    @Override
    public void collideWith(GameWorld world, ForestTile forestTile) {
        collideWith(world, (Collidable) forestTile);
    }

    @Override
    public void collideWith(GameWorld world, Tile tile) {
        getCollisionBox().displaceIfOverlapping(tile.getCollisionBox());
    }
}
