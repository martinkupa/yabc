package org.paradigmas.model;

public abstract class Tile extends Entity implements Collidable {

    private final CollisionBox hitbox;

    public Tile(Position initialPosition, int width, int height) {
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

}
