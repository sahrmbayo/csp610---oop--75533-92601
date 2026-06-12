package smartlib.concurrency;

import smartlib.domain.Book;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class ThreadSafeCatalogue {

    private final ConcurrentHashMap<String, Book> books;
    private final ReadWriteLock searchLock;

    public ThreadSafeCatalogue() {
        this.books = new ConcurrentHashMap<>();
        this.searchLock = new ReentrantReadWriteLock();
    }

    public void addBook(Book book) {
        books.put(book.getIsbn(), book);
    }

    public Optional<Book> findByIsbn(String isbn) {
        return Optional.ofNullable(books.get(isbn));
    }

    public List<Book> findByTitle(String titleFragment) {
        searchLock.readLock().lock();
        try {
            String lower = titleFragment.toLowerCase();
            return books.values().stream()
                    .filter(b -> b.getTitle().toLowerCase().contains(lower))
                    .collect(Collectors.toList());
        } finally {
            searchLock.readLock().unlock();
        }
    }

    public List<Book> findByAuthor(String authorName) {
        searchLock.readLock().lock();
        try {
            String lower = authorName.toLowerCase();
            return books.values().stream()
                    .filter(b -> b.getAuthor().toLowerCase().contains(lower))
                    .collect(Collectors.toList());
        } finally {
            searchLock.readLock().unlock();
        }
    }

    public List<Book> findAvailable() {
        return books.values().stream()
                .filter(Book::isAvailable)
                .collect(Collectors.toList());
    }

    public List<Book> filter(Predicate<Book> predicate) {
        searchLock.readLock().lock();
        try {
            return books.values().stream()
                    .filter(predicate)
                    .collect(Collectors.toList());
        } finally {
            searchLock.readLock().unlock();
        }
    }

    public boolean removeBook(String isbn) {
        return books.remove(isbn) != null;
    }

    public int size() {
        return books.size();
    }

    public Collection<Book> allBooks() {
        return Collections.unmodifiableCollection(books.values());
    }
}
