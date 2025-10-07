package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;

/**
 * Bullets are small, {@link Ephemeral} projectiles fired by {@link Tank}s.
 * They die on impact and may damage some entities.
 */
@NotNullByDefault
public class Bullet extends Entity implements Collidable, Actor, Ephemeral {
    private static final double SHOOT_SPEED = 500.0;
    private static final int BULLET_SIZE = 6;

    final Tank shooter;
    final Facing facing;
    final int damage;
    private final CollisionBox collisionBox;
    private final Component ephemeral;
    private final Act act;

    Bullet(Tank shooter, Facing facing, int damage) {
        this.shooter = shooter;
        this.damage = damage;
        this.facing = facing;
        this.collisionBox = new CollisionBox(
                shooter.getPosition(),
                BULLET_SIZE, BULLET_SIZE);

        this.ephemeral = new Component();
        this.act = createAct();
    }

    private Act createAct() {
        return new Act() {
            @Override
            void play(GameWorld world, double deltaTime) {
                Position displacement = facing.direction.scale(SHOOT_SPEED * deltaTime);
                collisionBox.position = collisionBox.position.add(displacement);
                if (!world.isBoxInBounds(collisionBox))
                    getEphemeral().notifyDeath();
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
        return ephemeral;
    }

    @Override
    public Position getPosition() {
        return getCollisionBox().position;
    }

    @Override
    public void collideWith(GameWorld world, Collidable collidable) {
        collidable.collideWith(world, this);
    }

    @Override
    public void collideWith(GameWorld world, Bullet bullet) {
        getEphemeral().notifyDeath();
    }

    @Override
    public void collideWith(GameWorld world, Tile tile) {
        getEphemeral().notifyDeath();
    }

    @Override
    public void collideWith(GameWorld world, Tank tank) {
        if (tank == shooter)
            return;
        tank.getKillable().takeDamage(this.damage);
        getEphemeral().notifyDeath();
    }

    @Override
    public void collideWith(GameWorld world, ForestTile forestTile) { /* ignored */ }

    @Override
    public void collideWith(GameWorld world, WaterTile waterTile) { /* ignored */ }

    @Override
    public void accept(EntityVisitor visitor) {
        visitor.visit(this);
    }

    @Override
    public void accept(TraitVisitor visitor) {
        visitor.visit((Actor) this);
        visitor.visit((Collidable) this);
        visitor.visit((Ephemeral) this);
    }
}
