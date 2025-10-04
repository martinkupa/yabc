package org.paradigmas.model;

public abstract class Tank extends Entity implements Killable, Collidable {
    private final CollisionBox collisionBox;
    protected Component killable;
    private Facing facing;
    protected final double speed;
    Tank(Position initialPosition, int width, int height, double speed) {
        this.collisionBox = new CollisionBox(initialPosition, width, height);
        this.facing = Facing.DOWN;
        this.speed = speed;
    }
    // verificamos al mover el ttanque que no se vaya fuera de los limites del mapa
   protected void moveTank(double deltaTime){
       Position endPosition = getPosition();
       switch (getFacing()) {
           case UP -> endPosition = getPosition().add(0, -(int) (speed*deltaTime));
           case DOWN -> endPosition = getPosition().add(0, (int)(speed*deltaTime));
           case LEFT -> endPosition = getPosition().add(-(int) (speed*deltaTime), 0);
           case RIGHT -> endPosition = getPosition().add((int) (speed*deltaTime), 0);
       }
       getCollisionBox().position = endPosition;
    }

    @Override
    public CollisionBox getCollisionBox() {
        return collisionBox;
    }

    @Override
    public Position getPosition() {
        return getCollisionBox().position;
    }
    //TODO
    protected void setFacing(Facing facing) {
        this.facing = facing;
    }

    public Facing getFacing() {
        return facing;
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

}
