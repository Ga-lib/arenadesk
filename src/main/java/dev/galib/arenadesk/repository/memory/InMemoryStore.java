package dev.galib.arenadesk.repository.memory;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongFunction;
import java.util.function.ToLongFunction;

/** Thread-safe id-keyed table used by the in-memory repositories. */
final class InMemoryStore<T> {
    private final Map<Long, T> rows = new ConcurrentSkipListMap<>();
    private final AtomicLong sequence = new AtomicLong();
    private final ToLongFunction<T> idOf;

    InMemoryStore(ToLongFunction<T> idOf) {
        this.idOf = idOf;
    }

    /** Inserts when the id is 0, otherwise replaces the existing row. */
    T save(T item, LongFunction<T> withId) {
        long id = idOf.applyAsLong(item);
        if (id == 0) {
            id = sequence.incrementAndGet();
            item = withId.apply(id);
        } else {
            sequence.accumulateAndGet(id, Math::max);
        }
        rows.put(id, item);
        return item;
    }

    Optional<T> get(long id) {
        return Optional.ofNullable(rows.get(id));
    }

    List<T> all() {
        return List.copyOf(rows.values());
    }

    Collection<T> values() {
        return rows.values();
    }

    void remove(long id) {
        rows.remove(id);
    }
}
