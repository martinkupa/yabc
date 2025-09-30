package org.paradigmas.model;

public class Bullet extends Entity implements Collidable, Actor, Ephemeral {
    final Tank shooter;
    final Facing facing;
    final int damage;
    private final CollisionBox collisionBox;
    private final Component ephemeralComponent;
    private final Act act;
    private final static double shootSpeed = 500;
    Bullet(Tank shooter, Facing facing, int damage) {
        this.shooter = shooter;
        this.damage =  damage;
        this.facing = facing;
        Position shooterCenter = shooter.getCollisionBox().getCenter();
        this.collisionBox = new CollisionBox(
                new Position(shooterCenter.x() - 6/2, shooterCenter.y() - 6/2),
                6, 6);

        this.ephemeralComponent = new Component();
        this.act = new Act() {
            @Override
            void play(GameWorld world, double deltaTime) {
                double dt = deltaTime;
                Position displacement;
                switch (facing) {
                    case UP -> displacement = new Position(0, -(int) (shootSpeed*dt));
                    case DOWN -> displacement = new Position(0, (int)(shootSpeed*dt));
                    case LEFT -> displacement = new Position(-(int)(shootSpeed*dt), 0);
                    case RIGHT -> displacement = new Position((int)(shootSpeed*dt), 0);
                    default -> displacement = Position.ZERO;
                }
                collisionBox.position = collisionBox.position.add(displacement);

                // si sale del mundo se muere
                if (collisionBox.position.x() < 0 ||
                        collisionBox.position.y() < 0 ||
                        collisionBox.position.x() > world.width - collisionBox.width ||
                        collisionBox.position.y() > world.height - collisionBox.height) {
                    Bullet.this.getEphemeral().notifyDeath();
                }

            }
        };
    }

    @Override
    public Act getAct() {
        return act;
    }

    @Override
    public CollisionBox getCollisionBox() {
        return collisionBox;
    }

    @Override
    public Component getEphemeral() {
        return ephemeralComponent;
    }

    @Override
    public Position getPosition() {
        return getCollisionBox().position;
    }
}
