package smartlib.functional;

import org.junit.jupiter.api.Test;
import smartlib.domain.Book;

import static org.junit.jupiter.api.Assertions.*;

class FunctionalExamplesTest {

    @Test
    void shouldCheckAvailableAndPublishedAfter2010() {
        FunctionalExamples examples = new FunctionalExamples();

        Book book = new Book(
                "ISBN001",
                "Modern Java",
                "Author A",
                "Programming",
                2020,
                2,
                2
        );

        assertTrue(examples.isAvailableAndPublishedAfter2010(book));
    }

    @Test
    void shouldCheckUnavailableOrOldBook() {
        FunctionalExamples examples = new FunctionalExamples();

        Book unavailableBook = new Book(
                "ISBN002",
                "Old Java",
                "Author B",
                "Programming",
                1999,
                1,
                0
        );

        assertTrue(examples.isUnavailableOrOld(unavailableBook));
    }

    @Test
    void shouldTransformRawIsbnIntoFormattedBookIdentifier() {
        FunctionalExamples examples = new FunctionalExamples();

        String result = examples.transformRawIsbn("978-0134685991");

        assertEquals("BOOK-9780134685991", result);
    }

    @Test
    void shouldRejectShortIsbn() {
        FunctionalExamples examples = new FunctionalExamples();

        assertThrows(IllegalArgumentException.class, () -> {
            examples.transformRawIsbn("12");
        });
    }
}