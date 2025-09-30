package org.paradigmas.model;

import java.util.HashMap;
import java.util.Map;

public class PlayerTank extends Tank implements Actor {
    private final Map<PlayerEffect, Double> activeEffects;
    private final Act act;

    public PlayerTank(Position position) {
        super(position, 20, 20,250);
        this.activeEffects = new HashMap<>();
        this.killableComponent = new Killable.Component(3) {
            @Override
            public boolean takeDamage(int damage) {
                if (PlayerTank.this.hasEffect(PlayerEffect.INVINCIBILITY))
                    return false;
                return super.takeDamage(damage);
            }
        };

        this.act = new Act() {
            @Override
            void play(GameWorld world, double deltaTime) {
                double dt = deltaTime;
                activeEffects.replaceAll((e, duration) -> duration - dt);
                activeEffects.entrySet().removeIf(duration -> duration.getValue() <= 0);
                var actions = world.getPlayerActions(PlayerTank.this);
                if (PlayerTank.this.hasEffect(PlayerEffect.STUNNED))
                    return;
                if (actions.contains(PlayerAction.SHOOT)) {
                    Bullet bullet;
                    if(PlayerTank.this.hasEffect(PlayerEffect.OVERKILL)){
                         bullet = new Bullet(PlayerTank.this, PlayerTank.this.getFacing(), 10000);
                    }
                    else{
                         bullet = new Bullet(PlayerTank.this, PlayerTank.this.getFacing(), 1);
                    }
                    world.registerEntityWhenPossible(bullet)
                            .onSuccess(_ -> {
                                System.out.println("Ne bullet");
                                world.activateGameEvent(GameEvent.SHOOT);
                            })
                            .onFailure(e -> System.out.println("No se puede disparar ahora: " + e.getCause()));
                    //ESTO NO ES
                    //actions.add(PlayerAction.GO_UP);
                }
                /* bug con el stun
                 if(!PlayerTank.this.hasEffect(PlayerEffect.STUNNED)){
                    if(actions.contains(PlayerAction.GO_UP)){
                        PlayerTank.this.setFacing(Direction.UP);
                        PlayerTank.this.moveTank(new Position(0,-1),world);
                    } else if (actions.contains(PlayerAction.GO_DOWN)) {
                        PlayerTank.this.setFacing(Direction.DOWN);
                        PlayerTank.this.moveTank(new Position(0,1),world);
                    }
                    else if (actions.contains(PlayerAction.GO_RIGHT)){
                        PlayerTank.this.setFacing(Direction.RIGHT);
                        PlayerTank.this.moveTank(new Position(1,0),world);
                    }
                    else if (actions.contains(PlayerAction.GO_LEFT)){
                        PlayerTank.this.setFacing(Direction.LEFT);
                        PlayerTank.this.moveTank(new Position(-1,0),world);
                    }
                }
                */

                if(actions.contains(PlayerAction.GO_UP)){
                    PlayerTank.this.setFacing(Facing.UP);
                    PlayerTank.this.moveTank(new Position(0,-(int)(PlayerTank.this.speed*dt)),world);
                } else if (actions.contains(PlayerAction.GO_DOWN)) {
                    PlayerTank.this.setFacing(Facing.DOWN);
                    PlayerTank.this.moveTank(new Position(0,(int)(PlayerTank.this.speed*dt)),world);
                }
                else if (actions.contains(PlayerAction.GO_RIGHT)){
                    PlayerTank.this.setFacing(Facing.RIGHT);
                    PlayerTank.this.moveTank(new Position((int)(PlayerTank.this.speed*dt),0),world);
                }
                else if (actions.contains(PlayerAction.GO_LEFT)){
                    PlayerTank.this.setFacing(Facing.LEFT);
                    PlayerTank.this.moveTank(new Position(-(int)(PlayerTank.this.speed*dt),0),world);
                }
            }
        };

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
        return killableComponent;
    }

}
