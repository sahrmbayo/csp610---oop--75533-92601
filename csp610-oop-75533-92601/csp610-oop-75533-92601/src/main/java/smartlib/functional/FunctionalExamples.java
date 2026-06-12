package smartlib.functional;

import smartlib.domain.Book;
import smartlib.domain.Member;
import smartlib.domain.MembershipType;
import smartlib.domain.NotificationChannel;

import java.time.LocalDate;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class FunctionalExamples {

    public static String normalizeIsbn(String rawIsbn) {
        return rawIsbn.replace("-", "").replace(" ", "").trim();
    }

    public static String validateIsbn(String isbn) {
        if (isbn.length() < 5) {
            throw new IllegalArgumentException("ISBN is too short");
        }

        return isbn;
    }

    public static String formatBookId(String isbn) {
        return "BOOK-" + isbn.toUpperCase(Locale.ROOT);
    }

    public boolean isAvailableAndPublishedAfter2010(Book book) {
        Predicate<Book> available = Book::isAvailable;
        Predicate<Book> publishedAfter2010 = b -> b.yearPublished() > 2010;

        return available.and(publishedAfter2010).test(book);
    }

    public boolean isUnavailableOrOld(Book book) {
        Predicate<Book> unavailable = Predicate.not(Book::isAvailable);
        Predicate<Book> oldBook = b -> b.yearPublished() < 2000;

        return unavailable.or(oldBook).test(book);
    }

    public String transformRawIsbn(String rawIsbn) {
        Function<String, String> normalize = FunctionalExamples::normalizeIsbn;
        Function<String, String> validate = FunctionalExamples::validateIsbn;
        Function<String, String> format = FunctionalExamples::formatBookId;

        return validate
                .compose(normalize)
                .andThen(format)
                .apply(rawIsbn);
    }

    public static void demonstrateMethodReferences() {
        // 1. Static method reference
        Function<String, String> normalized = FunctionalExamples::normalizeIsbn;

        // 2. Instance method reference of a particular object
        FunctionalExamples examples = new FunctionalExamples();
        Function<String, String> formatter = examples::transformRawIsbn;

        // 3. Instance method reference of an arbitrary object of a particular type
        Function<Book, String> titleGetter = Book::title;

        // 4. Constructor reference
        Supplier<Member> memberSupplier = () -> new Member(
                "M001",
                "Default Member",
                "member@example.com",
                "077000000",
                MembershipType.STANDARD,
                LocalDate.now(),
                NotificationChannel.EMAIL
        );

        normalized.apply("978-0134685991");
        formatter.apply("978-0134685991");
        titleGetter.apply(new Book("ISBN001", "Java", "Author", "CS", 2020, 1, 1));
        memberSupplier.get();
    }
}