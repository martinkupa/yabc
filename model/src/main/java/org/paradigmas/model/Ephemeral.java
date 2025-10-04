package org.paradigmas.model;

import java.util.ArrayList;
import java.util.List;

/**
 * That which has an end.
 * @see Component#notifyDeath()
 */
public interface Ephemeral {
    class Component {
        private final List<Runnable> handlers = new ArrayList<>();
        private boolean died = false;

        void onDeath(Runnable handler) { handlers.add(handler); }
        void notifyDeath() {
            if (died)
                return;
            died = true;
            for (var handler : this.handlers)
                handler.run();
        }
    }

    Ephemeral.Component getEphemeral();
}
