package org.paradigmas.model;

import org.jetbrains.annotations.NotNullByDefault;

import java.util.ArrayList;
import java.util.List;

/**
 * That which has an end.
 *
 * @see Component#notifyDeath()
 */
@NotNullByDefault
public interface Ephemeral {
    Component getEphemeral();

    class Component {
        private final List<Runnable> handlers = new ArrayList<>();
        private boolean died = false;

        void onDeath(Runnable handler) {
            handlers.add(handler);
        }

        void notifyDeath() {
            if (died)
                return;
            died = true;
            for (var handler : this.handlers)
                handler.run();
        }
    }
}
