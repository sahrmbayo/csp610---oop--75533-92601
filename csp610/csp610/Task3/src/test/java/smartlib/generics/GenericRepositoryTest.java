package smartlib.generics;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import smartlib.domain.Book;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class GenericRepositoryTest {

    private GenericRepository<Book, String> repository;
    private Book book1;
    private Book book2;
    private Book book3;

    @BeforeEach
    void setUp() {
        // Create repository that uses ISBN as ID
        repository = new GenericRepository<>(Book::getIsbn);
        
        // Create test books
        book1 = new Book("978-0123456789", "Effective Java", "Osman", "Backend dev", 2023,10);
        book2 = new Book("978-0987654321", "Clean Code", "Alusine", "Fronteend Dev", 2025,20);
        book3 = new Book("978-1111111111", "Design Patterns", "Mohamed", "Devops", 2025,9);
    }

    @Test
    void saveAndFindById_ShouldWorkCorrectly() {
        repository.save(book1);
        
        Optional<Book> found = repository.findById("978-0123456789");
        assertTrue(found.isPresent());
        assertEquals(book1, found.get());
    }

    @Test
    void findById_WithNonExistingId_ShouldReturnEmpty() {
        Optional<Book> found = repository.findById("999-9999999999");
        assertTrue(found.isEmpty());
    }

    @Test
    void findById_WithNullId_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            repository.findById(null));
    }

    @Test
    void save_WithNullEntity_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            repository.save(null));
    }

    @Test
    void findAll_ShouldReturnAllSavedBooks() {
        repository.save(book1);
        repository.save(book2);
        repository.save(book3);
        
        List<Book> allBooks = repository.findAll();
        assertEquals(3, allBooks.size());
        assertTrue(allBooks.containsAll(Arrays.asList(book1, book2, book3)));
    }

    @Test
    void findAll_WithNoBooks_ShouldReturnEmptyList() {
        List<Book> allBooks = repository.findAll();
        assertTrue(allBooks.isEmpty());
    }

    @Test
    void findBy_WithPredicate_ShouldReturnMatchingBooks() {
        repository.save(book1);
        repository.save(book2);
        repository.save(book3);
        
        // Find books published after 2000
        List<Book> recentBooks = repository.findBy(b -> b.getYearPublished() > 2000);
        assertEquals(2, recentBooks.size());
        assertTrue(recentBooks.contains(book1));
        assertTrue(recentBooks.contains(book2));
        assertFalse(recentBooks.contains(book3));
    }

    @Test
    void findBy_WithNullPredicate_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            repository.findBy(null));
    }

    @Test
    void deleteById_WithExistingId_ShouldReturnTrue() {
        repository.save(book1);
        boolean deleted = repository.deleteById("978-0123456789");
        assertTrue(deleted);
        
        // Verify it's actually deleted
        Optional<Book> found = repository.findById("978-0123456789");
        assertTrue(found.isEmpty());
    }

    @Test
    void deleteById_WithNonExistingId_ShouldReturnFalse() {
        boolean deleted = repository.deleteById("999-9999999999");
        assertFalse(deleted);
    }

    @Test
    void deleteById_WithNullId_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            repository.deleteById(null));
    }

    @Test
    void count_ShouldReturnCorrectCount() {
        assertEquals(0, repository.count());
        
        repository.save(book1);
        assertEquals(1, repository.count());
        
        repository.save(book2);
        assertEquals(2, repository.count());
    }

    @Test
    void saveAll_ShouldSaveAllEntities() {
        List<Book> books = Arrays.asList(book1, book2, book3);
        repository.saveAll(books);
        
        assertEquals(3, repository.count());
        assertTrue(repository.findAll().containsAll(books));
    }

    @Test
    void saveAll_WithNullCollection_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            repository.saveAll(null));
    }

    @Test
    void findAllSorted_ShouldReturnBooksSortedById() {
        repository.save(book3); // ISBN: 978-1111111111
        repository.save(book1); // ISBN: 978-0123456789
        repository.save(book2); // ISBN: 978-0987654321
        
        List<Book> sorted = repository.findAllSorted();
        assertEquals(3, sorted.size());
        
        // Should be sorted by ISBN (natural ordering of String)
        assertEquals("978-0123456789", sorted.get(0).getIsbn()); // book1
        assertEquals("978-0987654321", sorted.get(1).getIsbn()); // book2
        assertEquals("978-1111111111", sorted.get(2).getIsbn()); // book3
    }

    @Test
    void exists_WithMatchingPredicate_ShouldReturnTrue() {
        repository.save(book1);
        repository.save(book2);
        
        boolean exists = repository.exists(b -> b.getTitle().equals("Effective Java"));
        assertTrue(exists);
    }

    @Test
    void exists_WithNoMatchingPredicate_ShouldReturnFalse() {
        repository.save(book1);
        repository.save(book2);
        
        boolean exists = repository.exists(b -> b.getTitle().equals("Nonexistent Book"));
        assertFalse(exists);
    }

    @Test
    void countBy_WithMatchingPredicate_ShouldReturnCorrectCount() {
        repository.save(book1);
        repository.save(book2);
        repository.save(book3);
        
        long count = repository.countBy(b -> b.getYearPublished() > 2000);
        assertEquals(2, count); // book1 (2018) and book2 (2020)
    }
}
