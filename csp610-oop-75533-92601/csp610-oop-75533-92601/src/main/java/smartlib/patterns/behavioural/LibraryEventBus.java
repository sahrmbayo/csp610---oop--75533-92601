package smartlib.patterns.behavioural;

import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Event publisher / broker.
 */
public class LibraryEventBus {

    private final CopyOnWriteArrayList<LibraryEventListener> listeners =
            new CopyOnWriteArrayList<>();

    public void subscribe(LibraryEventListener listener) {
        listeners.add(listener);
    }

    public void unsubscribe(LibraryEventListener listener) {
        listeners.remove(listener);
    }

    public void publish(LibraryEvent event) {
        for (LibraryEventListener listener : listeners) {
            try {
                listener.onEvent(event);
            } catch (RuntimeException ex) {
                System.out.println("[EVENT BUS ERROR] Listener failed: " + ex.getMessage());
            }
        }
    }

    public int listenerCount() {
        return listeners.size();
    }
}