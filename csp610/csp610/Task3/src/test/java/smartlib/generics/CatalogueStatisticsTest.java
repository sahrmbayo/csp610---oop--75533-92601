package smartlib.generics;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import smartlib.domain.Book;
import smartlib.domain.Loan;
import smartlib.domain.Member;
import smartlib.domain.MembershipType;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class CatalogueStatisticsTest {

    private List<Book> books;
    private List<Loan> loans;
    private Book book1;
    private Book book2;
    private Book book3;
    private Member member1;
    private Member member2;

    @BeforeEach
    void setUp() {
        // Create test books
        book1 = new Book("978-0123456789", "Effective Java", "John Doe", "Programming", 2018, 5);
        book2 = new Book("978-0987654321", "Clean Code", "Robert Martin", "Programming", 2020, 3);
        book3 = new Book("978-1111111111", "Design Patterns", "Erich Gamma", "Programming", 1995, 2);
        books = Arrays.asList(book1, book2, book3);
        
        // Create test members
        member1 = new Member("M001", "John Doe", MembershipType.STANDARD);
        member2 = new Member("M002", "Jane Smith", MembershipType.STANDARD);
        
        // Create test loans
        loans = Arrays.asList(
                new Loan(book1, member1, LocalDate.of(2023, 1, 1), LocalDate.of(2023, 1, 15)),
                new Loan(book1, member2, LocalDate.of(2023, 1, 2), LocalDate.of(2023, 1, 16)),
                new Loan(book1, member1, LocalDate.of(2023, 1, 3), LocalDate.of(2023, 1, 17)), // Third loan for book1
                new Loan(book2, member1, LocalDate.of(2023, 1, 4), LocalDate.of(2023, 1, 18)), // First loan for book2
                new Loan(book2, member2, LocalDate.of(2023, 1, 5), LocalDate.of(2023, 1, 19)), // Second loan for book2
                new Loan(book1, member2, LocalDate.of(2023, 1, 6), LocalDate.of(2023, 1, 20))  // Fourth loan for book1
        );
    }

    @Test
    void totalAvailableCopies_ShouldReturnCorrectSum() {
        int total = CatalogueStatistics.totalAvailableCopies(books);
        assertEquals(5, total); // 3 (book1 available) + 0 (book2 available) + 2 (book3 available)
    }

    @Test
    void totalAvailableCopies_WithNullCollection_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            CatalogueStatistics.totalAvailableCopies(null));
    }

    @Test
    void filterAvailable_ShouldReturnOnlyAvailableBooks() {
        List<Book> available = CatalogueStatistics.filterAvailable(books);
        assertEquals(2, available.size());
        assertTrue(available.contains(book1));
        assertTrue(available.contains(book3));
        assertFalse(available.contains(book2)); // book2 has 0 available copies
    }

    @Test
    void filterAvailable_WithNullCollection_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            CatalogueStatistics.filterAvailable(null));
    }

    @Test
    void averagePublicationYear_ShouldReturnCorrectAverage() {
        double avg = CatalogueStatistics.averagePublicationYear(books);
        assertEquals(2011.0, avg, 0.01); // (2018 + 2020 + 1995) / 3 = 2011
    }

    @Test
    void averagePublicationYear_WithEmptyList_ShouldReturnZero() {
        double avg = CatalogueStatistics.averagePublicationYear(Collections.emptyList());
        assertEquals(0.0, avg);
    }

    @Test
    void averagePublicationYear_WithNullList_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            CatalogueStatistics.averagePublicationYear(null));
    }

    @Test
    void copyAvailableTo_ShouldCopyOnlyAvailableBooks() {
        List<Book> destination = new ArrayList<>();
        CatalogueStatistics.copyAvailableTo(books, destination);
        
        assertEquals(2, destination.size());
        assertTrue(destination.contains(book1));
        assertTrue(destination.contains(book3));
    }

    @Test
    void copyAvailableTo_WithNullSource_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            CatalogueStatistics.copyAvailableTo(null, new ArrayList<>()));
    }

    @Test
    void copyAvailableTo_WithNullDestination_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            CatalogueStatistics.copyAvailableTo(books, null));
    }

    @Test
    void addAll_ShouldAddAllItemsToDestination() {
        List<String> destination = new ArrayList<>();
        CatalogueStatistics.addAll(destination, "A", "B", "C");
        
        assertEquals(3, destination.size());
        assertTrue(destination.containsAll(Arrays.asList("A", "B", "C")));
    }

    @Test
    void addAll_WithNullDestination_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            CatalogueStatistics.addAll(null, "A", "B"));
    }

    @Test
    void mostBorrowedBook_ShouldReturnMostFrequentlyBorrowedBook() {
        Optional<CatalogueStatistics.Pair<Book, Long>> result = 
                CatalogueStatistics.mostBorrowedBook(loans);
        
        assertTrue(result.isPresent());
        CatalogueStatistics.Pair<Book, Long> pair = result.get();
        assertEquals(book1, pair.first()); // book1 has 4 loans, book2 has 2 loans
        assertEquals(4L, pair.second().longValue()); // book1 borrowed 4 times
    }

    @Test
    void mostBorrowedBook_WithEmptyLoans_ShouldReturnEmptyOptional() {
        Optional<CatalogueStatistics.Pair<Book, Long>> result = 
                CatalogueStatistics.mostBorrowedBook(Collections.emptyList());
        
        assertTrue(result.isEmpty());
    }

    @Test
    void mostBorrowedBook_WithNullLoans_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            CatalogueStatistics.mostBorrowedBook(null));
    }

    @Test
    void max_ShouldReturnMaximumElement() {
        List<Integer> numbers = Arrays.asList(3, 1, 4, 1, 5, 9, 2, 6);
        Integer max = CatalogueStatistics.max(numbers);
        assertEquals(9, max);
    }

    @Test
    void max_WithStrings_ShouldReturnMaximumString() {
        List<String> words = Arrays.asList("apple", "zebra", "banana");
        String max = CatalogueStatistics.max(words);
        assertEquals("zebra", max);
    }

    @Test
    void max_WithEmptyCollection_ShouldThrowNoSuchElementException() {
        assertThrows(NoSuchElementException.class, () -> 
            CatalogueStatistics.max(Collections.emptyList()));
    }

    @Test
    void max_WithNullCollection_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            CatalogueStatistics.max(null));
    }
}
