package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;

/**
 * Visitor pattern interface for entity traits (capabilities / behaviours).
 *
 * <p>This interface provides default (no-op) {@code visit(...)} methods for
 * trait interfaces used throughout the model. Implementors can override only
 * the methods they need. Several specific visit methods delegate to broader categories (for
 * example, {@link #visit(Consumable)} delegates to {@link #visit(Ephemeral)}).</p>
 */
@NotNullByDefault
public interface TraitVisitor {
    default void visit(Collidable collidable) {
    }

    default void visit(Actor actor) {
    }

    default void visit(Ephemeral ephemeral) {
    }

    default void visit(Killable killable) {
        visit((Ephemeral) killable);
    }

    default void visit(Consumable consumable) {
        visit((Ephemeral) consumable);
    }
}
