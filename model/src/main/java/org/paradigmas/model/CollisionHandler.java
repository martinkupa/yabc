package org.paradigmas.model;
abstract class CollisionHandler<T1 extends Collidable, T2 extends Collidable> {
    private final Class<T1> entity1Class;
    private final Class<T2> entity2Class;

    CollisionHandler(Class<T1> entity1Class, Class<T2> entity2Class) {
        this.entity1Class = entity1Class;
        this.entity2Class = entity2Class;
    }

    @SuppressWarnings("unchecked")
    final void handleCollision(Collidable entity1, Collidable entity2) {
        boolean entity1IsType1 = this.entity1Class.isInstance(entity1);
        boolean entity2IsType1 = this.entity1Class.isInstance(entity2);
        boolean entity1IsType2 = this.entity2Class.isInstance(entity1);
        boolean entity2IsType2 = this.entity2Class.isInstance(entity2);
        boolean inOrder = entity1IsType1 && entity2IsType2;
        boolean reversedOrder = entity1IsType2 && entity2IsType1;

        T1 a1;
        T2 a2;
        if (inOrder) {
            a1 = (T1) entity1;
            a2 = (T2) entity2;
        } else if (reversedOrder) {
            a1 = (T1) entity2;
            a2 = (T2) entity1;
        } else return;
        onCollision(a1, a2);
    }

    protected abstract void onCollision(T1 entity1, T2 entity2);
}