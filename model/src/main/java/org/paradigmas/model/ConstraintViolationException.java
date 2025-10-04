package org.paradigmas.model;

public class ConstraintViolationException extends RuntimeException {
    public final Constraint cause;

    public ConstraintViolationException(Constraint cause) {
        super(cause.message);
        this.cause = cause;
    }

    public enum Constraint {
        DEAD_PLAYER_PERFORMED_ACTION("Dead players cannot perform actions."),
        PLAYER_SHOT_TWICE("Only one bullet per player is allowed on the world at any given time."),
        ENTITIES_MODIFIED_ON_ADVANCED("Cannot add/remove entities during GameWorld::advance.");
        private final String message;
        Constraint(String message) {
            this.message = message;
        }
    }
}
