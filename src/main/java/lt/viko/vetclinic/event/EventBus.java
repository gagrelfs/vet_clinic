package lt.viko.vetclinic.event;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Minimal publish/subscribe mechanism. Services publish events (a vaccination is due,
 * a visit changed status) without knowing who listens; the UI subscribes to show notifications.
 */
public class EventBus {
    private final Map<Class<?>, List<Consumer<Object>>> listeners = new ConcurrentHashMap<>();

    @SuppressWarnings("unchecked")
    public <E> void subscribe(Class<E> type, Consumer<E> listener) {
        listeners.computeIfAbsent(type, k -> new CopyOnWriteArrayList<>()).add((Consumer<Object>) listener);
    }

    public void publish(Object event) {
        for (Consumer<Object> listener : new ArrayList<>(listeners.getOrDefault(event.getClass(), List.of()))) {
            listener.accept(event);
        }
    }
}
