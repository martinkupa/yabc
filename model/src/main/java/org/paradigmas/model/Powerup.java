package org.paradigmas.model;

public abstract class Powerup extends Entity implements Actor, Consumable, Collidable {
    private final CollisionBox collisionBox;
    protected Act act;
    protected Consumption consumption;

    Powerup(Position intialPosition) {
        this.collisionBox = new CollisionBox(intialPosition,20,20);
        this.act = new Act() {
            @Override
            void play(GameWorld world, double deltaTime) {
            }
        };
    }

    @Override
    public CollisionBox getCollisionBox() {
        return collisionBox;
    }

    @Override
    public Act getAct() {
        return act;
    }

    @Override
    public Position getPosition() {
        return getCollisionBox().position;
    }

}

// some powerups have effects, others perform actions. All are consumed.