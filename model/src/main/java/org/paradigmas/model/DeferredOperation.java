package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Represents an asynchronic operation whose execution is deferred to a later time.
 *
 * @param <T> the type of the operation's result.
 */
@NotNullByDefault
class DeferredOperation<T> {
    private final Supplier<T> operation;
    @Nullable
    private Consumer<T> onSuccess;
    @Nullable
    private Consumer<Throwable> onFailure;
    private State state;
    @Nullable
    private T result;
    @Nullable
    private Throwable exception;

    DeferredOperation(Supplier<T> operation) {
        this.operation = operation;
        this.state = State.PENDING;
        this.result = null;
        this.exception = null;
    }


    public DeferredOperation<T> onSuccess(Consumer<T> onSuccess) {
        this.onSuccess = onSuccess;
        if (state == State.SUCCESS)
            onSuccess.accept(result);
        return this;
    }

    public DeferredOperation<T> onFailure(Consumer<Throwable> onFailure) {
        this.onFailure = onFailure;
        if (state == State.FAILURE)
            onFailure.accept(exception);
        return this;
    }

    public void ignoreFailure() {
        this.onFailure = _ -> {
        };
    }

    void run() {
        try {
            this.result = operation.get();
            this.state = State.SUCCESS;
            if (onSuccess != null)
                onSuccess.accept(result);
        } catch (Exception e) {
            this.exception = e;
            this.state = State.FAILURE;
            if (onFailure != null)
                onFailure.accept(e);
            else throw e;
        }
    }

    private enum State {
        SUCCESS,
        FAILURE,
        PENDING;
    }
}
