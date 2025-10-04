package org.paradigmas.model;

import java.util.function.Consumer;
import java.util.function.Supplier;

class DeferredOperation<T> {
    private Consumer<T> onSuccess;
    private Consumer<Exception> onFailure;

    private State state;
    private Object result;

    private final Supplier<T> operation;

    DeferredOperation(Supplier<T> operation) {
        this.operation = operation;
        this.state = State.PENDING;
        this.result = null;
    }

    public DeferredOperation<T> onSuccess(Consumer<T> onSuccess) {
        this.onSuccess = onSuccess;
        if (state == State.SUCCESS)
            onSuccess.accept((T)result);
        return this;
    }

    public DeferredOperation<T> onFailure(Consumer<Exception> onFailure) {
        this.onFailure = onFailure;
        if (state == State.FAILURE)
            onFailure.accept((Exception)result);
        return this;
    }

    public void ignoreFailure() {
        this.onFailure = _ -> {};
    }

    void run() {
        try {
            this.result = operation.get();
            this.state = State.SUCCESS;
            if (onSuccess != null)
                onSuccess.accept((T)result);
        } catch (Exception e) {
            this.result = e;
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
