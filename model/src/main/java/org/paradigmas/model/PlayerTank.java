package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents the player's controllable tank.
 * <p>
 * Handles player input, active effects, and bullet firing logic.
 */
@NotNullByDefault
public class PlayerTank extends Tank implements Actor {
    private final Map<PlayerEffect, Double> activeEffects;
    private final Act act;

    public PlayerTank(Position position) {
        super(position, 20, 20, 250);
        this.activeEffects = new HashMap<>();
        this.act = createAct();
        this.killable = new Component(3) {
            @Override
            public boolean takeDamage(int damage) {
                if (PlayerTank.this.hasEffect(PlayerEffect.INVINCIBILITY))
                    return false;
                return super.takeDamage(damage);
            }
        };
    }

    private Act createAct() {
        return new Act() {
            @Override
            void play(GameWorld world, double deltaTime) {
                activeEffects.replaceAll((e, duration) -> duration - deltaTime);
                activeEffects.entrySet().removeIf(duration -> duration.getValue() <= 0);
                if (hasEffect(PlayerEffect.STUNNED))
                    return;

                var actions = world.getPlayerActions(PlayerTank.this);
                for (var action : actions)
                    switch (action) {
                        case GO_UP -> setFacing(Facing.UP);
                        case GO_DOWN -> setFacing(Facing.DOWN);
                        case GO_LEFT -> setFacing(Facing.LEFT);
                        case GO_RIGHT -> setFacing(Facing.RIGHT);
                        case SHOOT -> {
                            var damage = hasEffect(PlayerEffect.OVERKILL) ? Integer.MAX_VALUE : 1;
                            world.registerEntityWhenPossible(createBullet(damage))
                                    .onSuccess(_ -> world.fire(GameEvent.SHOOT)).ignoreFailure();
                        }
                    }

                getCollisionBox().position = getPosition().add(getFacing().direction.scale(speed * deltaTime));
                getCollisionBox().position = world.clampBoxToBounds(getCollisionBox());
            }
        };
    }

    private Bullet createBullet(int damage) {
        return new Bullet(this, getFacing(), damage) {
            @Override
            public void collideWith(GameWorld world, PlayerTank playerTank) {
                if (playerTank == PlayerTank.this)
                    return;
                playerTank.applyEffect(PlayerEffect.STUNNED);
                this.getEphemeral().notifyDeath();
                collideWith(world, (Collidable) playerTank);
            }
        };
    }

    @Override
    public void collideWith(GameWorld world, Collidable collidable) {
        collidable.collideWith(world, this);
    }

    @Override
    public void collideWith(GameWorld world, Powerup up) {
        up.getConsumption().consumedBy(this);
    }

    @Override
    public Act getAct() {
        return act;
    }

    void applyEffect(PlayerEffect effect) {
        activeEffects.put(effect, effect.duration);
    }

    public boolean hasEffect(PlayerEffect effect) {
        return activeEffects.containsKey(effect);
    }

    @Override
    public Component getKillable() {
        return killable;
    }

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
