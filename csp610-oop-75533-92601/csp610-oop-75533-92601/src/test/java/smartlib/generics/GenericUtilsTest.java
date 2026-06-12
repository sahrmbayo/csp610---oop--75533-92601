package smartlib.generics;

import org.junit.jupiter.api.Test;
import smartlib.domain.Book;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class GenericUtilsTest {

    @Test
    void safeCastShouldReturnObjectWhenTypeMatches() {
        Object obj = new Book(
                "ISBN001",
                "Java Programming",
                "Joshua Bloch",
                "Programming",
                2018,
                2,
                2
        );

        Optional<Book> result = GenericUtils.safeCast(obj, Book.class);

        assertTrue(result.isPresent());
        assertEquals("Java Programming", result.get().title());
    }

    @Test
    void safeCastShouldReturnEmptyWhenTypeDoesNotMatch() {
        Object obj = "This is not a book";

        Optional<Book> result = GenericUtils.safeCast(obj, Book.class);

        assertTrue(result.isEmpty());
    }

    @Test
    void safeCastShouldReturnEmptyForNullObject() {
        Optional<Book> result = GenericUtils.safeCast(null, Book.class);

        assertTrue(result.isEmpty());
    }
}