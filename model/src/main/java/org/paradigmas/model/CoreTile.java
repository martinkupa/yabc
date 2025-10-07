package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;

/**
 * The core of the player's base, if destroyed the game ends.
 */
@NotNullByDefault
public class CoreTile extends Tile implements Killable {
    private final Component killableComponent;

    CoreTile(Position position) {
        super(position, 20, 20);
        this.killableComponent = new Component(1);
    }

    @Override
    public Component getKillable() {
        return killableComponent;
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
    public void accept(EntityVisitor visitor) {
        visitor.visit(this);
    }

    @Override
    public void accept(TraitVisitor visitor) {
        visitor.visit((Collidable) this);
        visitor.visit((Killable) this);
    }
}
