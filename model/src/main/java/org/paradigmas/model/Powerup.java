package org.paradigmas.model;

public abstract class Powerup extends Entity implements Consumable, Collidable {
    private final CollisionBox collisionBox;
    protected Consumption consumption;

    Powerup(Position intialPosition) {
        this.collisionBox = new CollisionBox(intialPosition,20,20);
    }

    @Override
    public CollisionBox getCollisionBox() {
        return collisionBox;
    }

    @Override
    public Position getPosition() {
        return getCollisionBox().position;
    }

}

// some powerups have effects, others perform actions. All are consumed.