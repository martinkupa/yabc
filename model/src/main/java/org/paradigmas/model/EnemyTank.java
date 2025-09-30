package org.paradigmas.model;

public class EnemyTank extends Tank implements Actor {
    private final Act act;
    protected double fireRate;
    private double shootColdown;
    protected double timeAction = 1 + Math.random() * 5;
    private Position lastPosition;
    private double stuckTime = 0;
    protected final int bulletDamage;



    EnemyTank(Position initialPosition, double fireRate,int maxHp,double speed){
        super(initialPosition, 20, 20,speed);
        this.fireRate = fireRate;
        this.shootColdown = fireRate;
        this.bulletDamage = 1;
        this.setFacing(randomDirection());
        this.killableComponent = new Component(maxHp);
        this.act = new Act() {
            @Override
            void play(GameWorld world, double deltaTime) {
                timeAction -= deltaTime;
                EnemyTank.this.shootColdown -= deltaTime;
                if (timeAction <= 0) {
                    timeAction = 1 + Math.random() * 5;  // nuevo intervalo 1..5s
                    setFacing(randomDirection());
                }

                // cambio la direccion del tanque
                switch (EnemyTank.this.getFacing()) {
                    case UP -> EnemyTank.this.moveTank(new Position(0, -(int) (EnemyTank.this.speed*deltaTime)), world);
                    case DOWN -> EnemyTank.this.moveTank(new Position(0, (int)(EnemyTank.this.speed*deltaTime)), world);
                    case LEFT -> EnemyTank.this.moveTank(new Position(-(int) (EnemyTank.this.speed*deltaTime), 0), world);
                    case RIGHT -> EnemyTank.this.moveTank(new Position((int) (EnemyTank.this.speed*deltaTime), 0), world);
                }

                // detectamos si esta atascado
                Position current = EnemyTank.this.getPosition();
                if (current.equals(lastPosition)) {
                    stuckTime += deltaTime;
                } else {
                    stuckTime = 0;
                    lastPosition = current;
                }
                if (stuckTime > 2.0) {
                    setFacing(randomDirection());
                    stuckTime = 0;
                    timeAction = 1 + Math.random() * 5;
                }
                if (EnemyTank.this.shootColdown <= 0 ){
                    var bullet = new Bullet(EnemyTank.this, EnemyTank.this.getFacing(), bulletDamage);
                    world.registerEntityWhenPossible(bullet)
                            .onFailure(e -> {
                                // opcional: log para debugging
                                System.out.println("Enemy bullet spawn failed: " + e.getMessage());
                            });
                    EnemyTank.this.shootColdown = EnemyTank.this.fireRate;
                }
            }
        };
    }

    @Override
    public Act getAct() {
        return act;
    }

    @Override
    public Component getKillable() {
        return killableComponent;
    }

    private static Facing randomDirection() {
        Facing[] vals = Facing.values();
        int i = (int) (Math.random() * 4);
        return vals[i];
    }

}
