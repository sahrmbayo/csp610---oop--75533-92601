package smartlib.concurrency;

import org.junit.jupiter.api.*;
import smartlib.domain.Book;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class ThreadSafeCatalogueTest {

    private ThreadSafeCatalogue catalogue;

    @BeforeEach
    void setUp() {
        catalogue = new ThreadSafeCatalogue();
    }

    private Book makeBook(String isbn, String title, String author, String genre, int copies) {
        return new Book(isbn, title, author, genre, 2021, copies);
    }

    @Test
    void testAddAndFindByIsbn() {
        Book book = makeBook("978-001", "Clean Code", "Robert Martin", "Tech", 3);
        catalogue.addBook(book);

        Optional<Book> found = catalogue.findByIsbn("978-001");

        assertTrue(found.isPresent());
        assertEquals("Clean Code", found.get().getTitle());
    }

    @Test
    void testFindByIsbnReturnsEmptyWhenNotPresent() {
        Optional<Book> found = catalogue.findByIsbn("NONEXISTENT");

        assertFalse(found.isPresent());
    }

    @Test
    void testFindByTitlePartialMatch() {
        catalogue.addBook(makeBook("978-002", "Effective Java", "Joshua Bloch", "Tech", 2));
        catalogue.addBook(makeBook("978-003", "Java Concurrency", "Brian Goetz", "Tech", 1));
        catalogue.addBook(makeBook("978-004", "Clean Code", "Robert Martin", "Tech", 4));

        List<Book> results = catalogue.findByTitle("java");

        assertEquals(2, results.size());
        assertTrue(results.stream().anyMatch(b -> b.getIsbn().equals("978-002")));
        assertTrue(results.stream().anyMatch(b -> b.getIsbn().equals("978-003")));
    }

    @Test
    void testFindByTitleIsCaseInsensitive() {
        catalogue.addBook(makeBook("978-005", "Design Patterns", "GoF", "Tech", 2));

        List<Book> results = catalogue.findByTitle("DESIGN");

        assertEquals(1, results.size());
        assertEquals("978-005", results.get(0).getIsbn());
    }

    @Test
    void testFindByAuthorReturnsMatchingBooks() {
        catalogue.addBook(makeBook("978-006", "Effective Java", "Joshua Bloch", "Tech", 3));
        catalogue.addBook(makeBook("978-007", "Java Puzzlers", "Joshua Bloch", "Tech", 2));
        catalogue.addBook(makeBook("978-008", "Clean Code", "Robert Martin", "Tech", 4));

        List<Book> results = catalogue.findByAuthor("Joshua Bloch");

        assertEquals(2, results.size());
    }

    @Test
    void testFindByAuthorIsCaseInsensitive() {
        catalogue.addBook(makeBook("978-009", "Refactoring", "Martin Fowler", "Tech", 2));

        List<Book> results = catalogue.findByAuthor("martin fowler");

        assertEquals(1, results.size());
    }

    @Test
    void testFindAvailableReturnsOnlyBooksWithCopies() {
        Book available = makeBook("978-010", "Available Book", "Author A", "Fiction", 3);
        Book unavailable = makeBook("978-011", "Checked Out", "Author B", "Fiction", 1);
        unavailable.checkout();

        catalogue.addBook(available);
        catalogue.addBook(unavailable);

        List<Book> results = catalogue.findAvailable();

        assertTrue(results.stream().anyMatch(b -> b.getIsbn().equals("978-010")));
        assertFalse(results.stream().anyMatch(b -> b.getIsbn().equals("978-011")));
    }

    @Test
    void testFilterWithCustomPredicate() {
        catalogue.addBook(makeBook("978-012", "Sci-Fi Story", "Author X", "SciFi", 2));
        catalogue.addBook(makeBook("978-013", "Fiction Novel", "Author Y", "Fiction", 3));
        catalogue.addBook(makeBook("978-014", "Another SciFi", "Author Z", "SciFi", 1));

        List<Book> sciFiBooks = catalogue.filter(b -> b.getGenre().equals("SciFi"));

        assertEquals(2, sciFiBooks.size());
    }

    @Test
    void testRemoveBookReturnsTrueWhenExists() {
        catalogue.addBook(makeBook("978-015", "To Remove", "Author", "Genre", 1));

        boolean removed = catalogue.removeBook("978-015");

        assertTrue(removed);
        assertFalse(catalogue.findByIsbn("978-015").isPresent());
    }

    @Test
    void testRemoveBookReturnsFalseWhenNotExists() {
        boolean removed = catalogue.removeBook("GHOST-ISBN");

        assertFalse(removed);
    }

    @Test
    void testSizeReflectsAddedBooks() {
        assertEquals(0, catalogue.size());

        catalogue.addBook(makeBook("978-016", "Book One", "Author", "Genre", 1));
        catalogue.addBook(makeBook("978-017", "Book Two", "Author", "Genre", 1));

        assertEquals(2, catalogue.size());
    }

    @Test
    void testConcurrentAddsDontLoseEntries() throws InterruptedException {
        int threadCount = 20;
        int booksPerThread = 50;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int t = 0; t < threadCount; t++) {
            final int threadId = t;
            executor.submit(() -> {
                try {
                    for (int i = 0; i < booksPerThread; i++) {
                        String isbn = "ISBN-T" + threadId + "-B" + i;
                        catalogue.addBook(makeBook(isbn, "Book " + isbn, "Author", "Genre", 1));
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(15, TimeUnit.SECONDS);
        executor.shutdown();

        assertEquals(threadCount * booksPerThread, catalogue.size());
    }

    @Test
    void testConcurrentReadsAndWritesDoNotThrow() throws InterruptedException {
        for (int i = 0; i < 100; i++) {
            catalogue.addBook(makeBook("SEED-" + i, "Seed Book " + i, "Author", "Genre", 2));
        }

        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger errorCount = new AtomicInteger(0);

        for (int t = 0; t < threadCount; t++) {
            final int threadId = t;
            executor.submit(() -> {
                try {
                    for (int i = 0; i < 50; i++) {
                        catalogue.findByTitle("Seed");
                        catalogue.findAvailable();
                        catalogue.addBook(makeBook(
                                "DYN-" + threadId + "-" + i, "Dynamic " + i, "Auth", "Gen", 1));
                        catalogue.findByAuthor("Author");
                    }
                } catch (Exception e) {
                    errorCount.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(15, TimeUnit.SECONDS);
        executor.shutdown();

        assertEquals(0, errorCount.get(), "No exceptions should occur during concurrent access");
    }

    @Test
    void testConcurrentCheckoutMaintainsAvailableCopiesConsistency() throws InterruptedException {
        Book book = makeBook("978-CONC", "Contested Book", "Author", "Genre", 5);
        catalogue.addBook(book);

        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successfulCheckouts = new AtomicInteger(0);

        for (int t = 0; t < threadCount; t++) {
            executor.submit(() -> {
                try {
                    if (book.checkout()) {
                        successfulCheckouts.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        assertEquals(5, successfulCheckouts.get(),
                "Only 5 checkouts should succeed for a book with 5 copies");
        assertEquals(0, book.getAvailableCopies(),
                "Available copies must be zero after all copies are checked out");
    }

    @Test
    void testConcurrentReturnsCopiesNeverExceedTotal() throws InterruptedException {
        Book book = makeBook("978-RET", "Return Test", "Author", "Genre", 3);
        book.checkout();
        book.checkout();
        book.checkout();
        catalogue.addBook(book);

        int threadCount = 15;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int t = 0; t < threadCount; t++) {
            executor.submit(() -> {
                try {
                    book.returnCopy();
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        assertTrue(book.getAvailableCopies() <= book.getTotalCopies(),
                "Available copies must never exceed total copies");
        assertEquals(book.getTotalCopies(), book.getAvailableCopies(),
                "All copies should be returned to maximum");
    }

    @Test
    void testAllBooksReturnsUnmodifiableView() {
        catalogue.addBook(makeBook("978-IMM", "Immutable View", "Author", "Genre", 1));

        assertThrows(UnsupportedOperationException.class, () ->
                catalogue.allBooks().clear()
        );
    }

    @Test
    void testAddingDuplicateIsbnOverwritesExistingEntry() {
        Book original = makeBook("978-DUP", "Original Title", "Author A", "Genre", 2);
        Book duplicate = makeBook("978-DUP", "Updated Title", "Author B", "Genre", 5);

        catalogue.addBook(original);
        catalogue.addBook(duplicate);

        assertEquals(1, catalogue.size());
        assertEquals("Updated Title", catalogue.findByIsbn("978-DUP").get().getTitle());
    }
}
