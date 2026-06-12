package smartlib.generics;

import smartlib.domain.Book;
import smartlib.domain.Loan;
import java.util.*;
import java.util.stream.Collectors;

public final class CatalogueStatistics {

    private CatalogueStatistics() {}


    public static int totalAvailableCopies(Collection<? extends Book> books) {
        Objects.requireNonNull(books, "books must not be null");
        return books.stream()
                .mapToInt(Book::getAvailableCopies)
                .sum();
    }
    public static List<Book> filterAvailable(Collection<? extends Book> books) {
        Objects.requireNonNull(books);
        return books.stream()
                .filter(Book::isAvailable)
                .collect(Collectors.toList());
    }
    public static <T extends Book> double averagePublicationYear(List<T> books) {
        Objects.requireNonNull(books);
        return books.stream()
                .mapToInt(Book::getYearPublished)
                .average()
                .orElse(0.0);
    }
    public static void copyAvailableTo(Collection<? extends Book> source,
                                       Collection<? super Book> destination) {
        Objects.requireNonNull(source);
        Objects.requireNonNull(destination);
        source.stream()
                .filter(Book::isAvailable)
                .forEach(destination::add);
    }
    @SafeVarargs
    public static <T> void addAll(Collection<? super T> destination, T... items) {
        Objects.requireNonNull(destination);
        for (T item : Objects.requireNonNull(items)) {
            destination.add(item);
        }
    }

    public record Pair<A, B>(A first, B second) {

        public Pair {
            Objects.requireNonNull(first,  "first must not be null");
            Objects.requireNonNull(second, "second must not be null");
        }

        @Override
        public String toString() {
            return "(" + first + ", " + second + ")";
        }
    }
    public static Optional<Pair<Book, Long>> mostBorrowedBook(
            Collection<? extends Loan> loans) {

        Objects.requireNonNull(loans);
        return loans.stream()
                .collect(Collectors.groupingBy(Loan::getBook, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> new Pair<>(e.getKey(), e.getValue()));
    }

    public static <T extends Comparable<? super T>> T max(Collection<T> collection) {
        Objects.requireNonNull(collection, "collection must not be null");
        if (collection.isEmpty()) {
            throw new NoSuchElementException("Collection must not be empty");
        }
        Iterator<T> it = collection.iterator();
        T max = it.next();
        while (it.hasNext()) {
            T next = it.next();
            if (next.compareTo(max) > 0) {
                max = next;
            }
        }
        return max;
    }
}