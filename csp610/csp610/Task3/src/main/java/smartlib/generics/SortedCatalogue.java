package smartlib.generics;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class SortedCatalogue<T extends Comparable<T>> implements Iterable<T> {

    private final TreeSet<T> items;
    public SortedCatalogue() {
        this.items = new TreeSet<>();
    }
    public SortedCatalogue(Comparator<T> comparator) {
        this.items = new TreeSet<>(Objects.requireNonNull(comparator));
    }
    public boolean add(T item) {
        return items.add(Objects.requireNonNull(item, "Item must not be null"));
    }
    public void addAll(Collection<? extends T> source) {
        Objects.requireNonNull(source).forEach(this::add);
    }
    public boolean remove(T item) {
        return items.remove(item);
    }
    public List<T> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(items));
    }
    public List<T> findBy(Predicate<T> predicate) {
        return items.stream()
                .filter(Objects.requireNonNull(predicate))
                .collect(Collectors.toList());  // preserves TreeSet order
    }
    public Optional<T> first() {
        return items.isEmpty() ? Optional.empty() : Optional.of(items.first());
    }
    public Optional<T> last() {
        return items.isEmpty() ? Optional.empty() : Optional.of(items.last());
    }
    public SortedSet<T> headSet(T pivot) {
        return Collections.unmodifiableSortedSet(items.headSet(pivot));
    }
    public SortedSet<T> tailSet(T pivot) {
        return Collections.unmodifiableSortedSet(items.tailSet(pivot));
    }
    public boolean contains(T item) { return items.contains(item); }
    public int size() { return items.size(); }

    public boolean isEmpty() { return items.isEmpty(); }

    public void drainTo(Collection<? super T> destination) {
        Objects.requireNonNull(destination).addAll(items);
    }

    @Override
    public Iterator<T> iterator() {
        return Collections.unmodifiableSet(items).iterator();
    }

    @Override
    public String toString() {
        return "SortedCatalogue" + items.toString();
    }
}
