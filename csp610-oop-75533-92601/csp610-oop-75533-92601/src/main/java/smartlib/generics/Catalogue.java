package smartlib.generics;

import smartlib.domain.Borrowable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * A type-safe, sorted catalogue of Borrowable items.
 *
 * @param <T> the type of item, must be Borrowable and Comparable
 */
public class Catalogue<T extends Borrowable & Comparable<T>> {

    private final List<T> items = new ArrayList<>();

    public void add(T item) {
        items.add(item);
    }

    public void remove(T item) {
        items.remove(item);
    }

    public List<T> findAll() {
        return List.copyOf(items);
    }

    /**
     * Return all items matching the given predicate.
     */
    public List<T> search(Predicate<T> predicate) {
        return items.stream()
                .filter(predicate)
                .toList();
    }

    /**
     * Return items sorted by the given key extractor.
     */
    public <K extends Comparable<K>> List<T> sortedBy(
            Function<? super T, ? extends K> keyExtractor) {

        return items.stream()
                .sorted(Comparator.comparing(keyExtractor))
                .toList();
    }

    /**
     * Copy all available items from another catalogue into this one.
     */
    public void addAllAvailable(Catalogue<? extends T> source) {
        source.findAll()
                .stream()
                .filter(Borrowable::isAvailable)
                .forEach(items::add);
    }

    /**
     * Batch-update a field for all items matching a predicate.
     */
    public void updateMatching(Predicate<T> predicate,
                               Consumer<? super T> updater) {

        items.stream()
                .filter(predicate)
                .forEach(updater);
    }

    /**
     * Return usage statistics grouped by a classifier function.
     */
    public <K> Map<K, Long> groupCount(
            Function<? super T, ? extends K> classifier) {

        return items.stream()
                .collect(Collectors.groupingBy(
                        classifier,
                        Collectors.counting()
                ));
    }
}