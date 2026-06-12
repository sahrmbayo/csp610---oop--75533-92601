package smartlib.generics;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
public class GenericRepository<T, ID extends Comparable<ID>>
        implements Repository<T, ID> {

    private final Map<ID, T> store;

    private final Function<T, ID> idExtractor;

    public GenericRepository(Function<T, ID> idExtractor) {
        this.idExtractor = Objects.requireNonNull(idExtractor, "idExtractor must not be null");
        this.store = Collections.synchronizedMap(new LinkedHashMap<>());
    }

    @Override
    public void save(T entity) {
        Objects.requireNonNull(entity, "Entity must not be null");
        store.put(idExtractor.apply(entity), entity);
    }

    @Override
    public Optional<T> findById(ID id) {
        Objects.requireNonNull(id, "ID must not be null");
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<T> findAll() {
        // Return a defensive copy to protect internal state
        return new ArrayList<>(store.values());
    }

    @Override
    public List<T> findBy(Predicate<T> predicate) {
        Objects.requireNonNull(predicate, "Predicate must not be null");
        return store.values().stream()
                .filter(predicate)
                .collect(Collectors.toList());
    }

    @Override
    public boolean deleteById(ID id) {
        Objects.requireNonNull(id, "ID must not be null");
        return store.remove(id) != null;
    }

    @Override
    public int count() {
        return store.size();
    }
    @Override
    public void saveAll(Collection<? extends T> entities) {
        Objects.requireNonNull(entities, "Entities collection must not be null");
        entities.forEach(this::save);
    }

    public List<T> findAllSorted() {
        TreeMap<ID, T> sorted = new TreeMap<>(store);
        return List.copyOf(sorted.values());
    }

    public boolean exists(Predicate<T> predicate) {
        return store.values().stream().anyMatch(predicate);
    }

    public long countBy(Predicate<T> predicate) {
        return store.values().stream().filter(predicate).count();
    }
}
