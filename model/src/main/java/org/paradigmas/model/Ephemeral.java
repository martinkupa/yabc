package org.paradigmas.model;

import java.util.ArrayList;
import java.util.List;

/**
 * That which has an end.
 * <br><br>
 * NOTE: <br>
 * Ideally this should be an interface with some default behaviour, but java doesnt allow
 * protected methods on interfaces so we're stuck with an abstract class.
 *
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
