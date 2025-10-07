package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;

/**
 * That which belongs to the GameWorld
 */
@NotNullByDefault
public abstract class Entity {
    public abstract Position getPosition();

    /**
     * Accepts a {@link EntityVisitor} and dispatches the call to the most specific
     * {@code visit} method corresponding to the lowest subclass in the hierarchy.
     *
     * @param visitor the visitor that will operate on this object
     */
    public abstract void accept(EntityVisitor visitor);

    /**
     * Accepts a {@link TraitVisitor} and invokes the corresponding {@code visit}
     * methods for each trait implemented by this class.
     *
     * @param visitor the visitor that will operate on this object
     */
    public abstract void accept(TraitVisitor visitor);
}
