package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;

/**
 * A destructible tile.
 */
@NotNullByDefault
public class BrickTile extends Tile implements Killable {
    private final Component killableComponent;

    BrickTile(Position position) {
        super(position, 20, 20);
        this.killableComponent = new Component(3);
    }

    @Override
    public void collideWith(GameWorld world, Collidable collidable) {
        collidable.collideWith(world, this);
    }

    @Override
    public void collideWith(GameWorld world, Bullet bullet) {
        getKillable().takeDamage(bullet.damage);
    }

    @Override
    public Component getKillable() {
        return killableComponent;
    }

    @Override
    public void accept(EntityVisitor visitor) {
        visitor.visit(this);
    }

    @Override
    public void accept(TraitVisitor visitor) {
        super.accept(visitor);
        visitor.visit((Killable) this);
    }

}
