package smartlib.functional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

public final class FunctionalUtils {

    private FunctionalUtils() { /* utility class — no instances */ }

    public static <T> Predicate<T> and(Predicate<T> a, Predicate<T> b) {
        return a.and(b);
    }
    public static <T> Predicate<T> or(Predicate<T> a, Predicate<T> b) {
        return a.or(b);
    }
    public static <T> Predicate<T> not(Predicate<T> predicate) {
        return predicate.negate();
    }

    public static <A, B, C> Function<A, C> compose(Function<A, B> f,
                                                   Function<B, C> g) {
        return f.andThen(g);
    }

    public static <T> Optional<T> max(List<T> list, Comparator<T> comparator) {
        return list.stream().max(comparator);
    }
    public static <T> Optional<T> min(List<T> list, Comparator<T> comparator) {
        return list.stream().min(comparator);
    }
    public static <T, R> Optional<R> mapNullable(T value, Function<T, R> mapper) {
        return Optional.ofNullable(value).map(mapper);
    }
}
