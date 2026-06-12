package smartlib.generics;

import org.junit.jupiter.api.Test;
import smartlib.domain.Book;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CatalogueTest {

    @Test
    void searchShouldReturnBooksMatchingPredicate() {
        Catalogue<Book> catalogue = new Catalogue<>();

        Book javaBook = new Book(
                "ISBN001",
                "Java Programming",
                "Joshua Bloch",
                "Programming",
                2018,
                3,
                3
        );

        Book oopBook = new Book(
                "ISBN002",
                "Object-Oriented Programming",
                "A. J. Fofanah",
                "Computer Science",
                2026,
                2,
                2
        );

        catalogue.add(javaBook);
        catalogue.add(oopBook);

        List<Book> results = catalogue.search(
                book -> book.genre().equals("Programming")
        );

        assertEquals(1, results.size());
        assertEquals(javaBook, results.get(0));
    }

    @Test
    void sortedByShouldSortBooksByYearPublished() {
        Catalogue<Book> catalogue = new Catalogue<>();

        Book book1 = new Book("ISBN001", "Book A", "Author A", "CS", 2022, 1, 1);
        Book book2 = new Book("ISBN002", "Book B", "Author B", "CS", 2018, 1, 1);
        Book book3 = new Book("ISBN003", "Book C", "Author C", "CS", 2020, 1, 1);

        catalogue.add(book1);
        catalogue.add(book2);
        catalogue.add(book3);

        List<Book> sorted = catalogue.sortedBy(Book::yearPublished);

        assertEquals(book2, sorted.get(0));
        assertEquals(book3, sorted.get(1));
        assertEquals(book1, sorted.get(2));
    }

    @Test
    void addAllAvailableShouldCopyOnlyAvailableBooks() {
        Catalogue<Book> source = new Catalogue<>();
        Catalogue<Book> destination = new Catalogue<>();

        Book availableBook = new Book(
                "ISBN001",
                "Available Book",
                "Author A",
                "CS",
                2020,
                2,
                1
        );

        Book unavailableBook = new Book(
                "ISBN002",
                "Unavailable Book",
                "Author B",
                "CS",
                2021,
                2,
                0
        );

        source.add(availableBook);
        source.add(unavailableBook);

        destination.addAllAvailable(source);

        assertEquals(1, destination.findAll().size());
        assertEquals(availableBook, destination.findAll().get(0));
    }

    @Test
    void updateMatchingShouldApplyUpdaterToMatchingBooks() {
        Catalogue<Book> catalogue = new Catalogue<>();

        Book book = new Book(
                "ISBN001",
                "Java Programming",
                "Joshua Bloch",
                "Programming",
                2018,
                2,
                2
        );

        catalogue.add(book);

        catalogue.updateMatching(
                item -> item.title().equals("Java Programming"),
                Book::borrowCopy
        );

        assertEquals(1, book.getAvailableCopies());
    }

    @Test
    void groupCountShouldProduceGenreFrequencyMap() {
        Catalogue<Book> catalogue = new Catalogue<>();

        catalogue.add(new Book("ISBN001", "Book A", "Author A", "Programming", 2018, 1, 1));
        catalogue.add(new Book("ISBN002", "Book B", "Author B", "Programming", 2019, 1, 1));
        catalogue.add(new Book("ISBN003", "Book C", "Author C", "Database", 2020, 1, 1));

        Map<String, Long> genreCount = catalogue.groupCount(Book::genre);

        assertEquals(2, genreCount.get("Programming"));
        assertEquals(1, genreCount.get("Database"));
    }

    @Test
    void groupCountShouldProduceYearlyPublicationHistogram() {
        Catalogue<Book> catalogue = new Catalogue<>();

        catalogue.add(new Book("ISBN001", "Book A", "Author A", "CS", 2020, 1, 1));
        catalogue.add(new Book("ISBN002", "Book B", "Author B", "CS", 2020, 1, 1));
        catalogue.add(new Book("ISBN003", "Book C", "Author C", "CS", 2021, 1, 1));

        Map<Integer, Long> yearCount = catalogue.groupCount(Book::yearPublished);

        assertEquals(2, yearCount.get(2020));
        assertEquals(1, yearCount.get(2021));
    }
}