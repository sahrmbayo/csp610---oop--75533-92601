package smartlib.functional;

import org.junit.jupiter.api.Test;
import smartlib.domain.Book;
import smartlib.domain.Loan;
import smartlib.domain.Member;
import smartlib.domain.MembershipType;
import smartlib.domain.NotificationChannel;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class LibraryAnalyticsTest {

    @Test
    void topBorrowedBooksShouldReturnMostBorrowedBooksFirst() {
        Member member = createMember("M001", MembershipType.STANDARD);

        Book javaBook = createBook("ISBN001", "Java Programming", "Joshua Bloch", "Programming", 2018, 3);
        Book oopBook = createBook("ISBN002", "OOP Techniques", "A. J. Fofanah", "Computer Science", 2026, 3);

        Loan loan1 = new Loan("L001", javaBook, member, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 15));
        Loan loan2 = new Loan("L002", javaBook, member, LocalDate.of(2026, 1, 2), LocalDate.of(2026, 1, 16));
        Loan loan3 = new Loan("L003", oopBook, member, LocalDate.of(2026, 1, 3), LocalDate.of(2026, 1, 17));

        LibraryAnalytics analytics = new LibraryAnalytics(
                List.of(loan1, loan2, loan3),
                List.of(member),
                List.of(javaBook, oopBook)
        );

        List<Book> result = analytics.topBorrowedBooks(1);

        assertEquals(1, result.size());
        assertEquals(javaBook, result.get(0));
    }

    @Test
    void overdueMembersShouldReturnMembersWithOverdueLoans() {
        Member member = createMember("M001", MembershipType.STANDARD);
        Book book = createBook("ISBN001", "Late Book", "Author A", "CS", 2020, 1);

        Loan overdueLoan = new Loan(
                "L001",
                book,
                member,
                LocalDate.now().minusDays(30),
                LocalDate.now().minusDays(10)
        );

        LibraryAnalytics analytics = new LibraryAnalytics(
                List.of(overdueLoan),
                List.of(member),
                List.of(book)
        );

        List<Member> overdueMembers = analytics.overdueMembers();

        assertEquals(1, overdueMembers.size());
        assertEquals(member, overdueMembers.get(0));
    }

    @Test
    void avgFineByMembershipShouldCalculateAverageFine() {
        Member standard1 = createMember("M001", MembershipType.STANDARD);
        Member standard2 = createMember("M002", MembershipType.STANDARD);
        Member student = createMember("M003", MembershipType.STUDENT);

        standard1.addFine(5.00);
        standard2.addFine(15.00);
        student.addFine(6.00);

        LibraryAnalytics analytics = new LibraryAnalytics(
                List.of(),
                List.of(standard1, standard2, student),
                List.of()
        );

        Map<MembershipType, Double> result = analytics.avgFineByMembership();

        assertEquals(10.00, result.get(MembershipType.STANDARD));
        assertEquals(6.00, result.get(MembershipType.STUDENT));
    }

    @Test
    void sortedAuthorsShouldReturnUniqueAuthorsAlphabetically() {
        Book book1 = createBook("ISBN001", "Book A", "Charlie Author", "CS", 2020, 1);
        Book book2 = createBook("ISBN002", "Book B", "Alice Author", "CS", 2021, 1);
        Book book3 = createBook("ISBN003", "Book C", "Charlie Author", "CS", 2022, 1);

        LibraryAnalytics analytics = new LibraryAnalytics(
                List.of(),
                List.of(),
                List.of(book1, book2, book3)
        );

        List<String> authors = analytics.sortedAuthors();

        assertEquals(List.of("Alice Author", "Charlie Author"), authors);
    }

    @Test
    void partitionByAvailabilityShouldSeparateAvailableAndUnavailableBooks() {
        Book availableBook = createBook("ISBN001", "Available Book", "Author A", "CS", 2020, 1);
        Book unavailableBook = new Book("ISBN002", "Unavailable Book", "Author B", "CS", 2021, 1, 0);

        LibraryAnalytics analytics = new LibraryAnalytics(
                List.of(),
                List.of(),
                List.of(availableBook, unavailableBook)
        );

        Map<Boolean, List<Book>> result = analytics.partitionByAvailability();

        assertEquals(1, result.get(true).size());
        assertEquals(1, result.get(false).size());
    }

    @Test
    void isbnListForAuthorShouldReturnCommaSeparatedIsbns() {
        Book book1 = createBook("ISBN001", "Book A", "Joshua Bloch", "Programming", 2018, 1);
        Book book2 = createBook("ISBN002", "Book B", "Joshua Bloch", "Programming", 2019, 1);

        LibraryAnalytics analytics = new LibraryAnalytics(
                List.of(),
                List.of(),
                List.of(book1, book2)
        );

        Optional<String> result = analytics.isbnListForAuthor("Joshua Bloch");

        assertTrue(result.isPresent());
        assertEquals("ISBN001, ISBN002", result.get());
    }

    @Test
    void loansPerMonthShouldCountLoansForGivenYear() {
        Member member = createMember("M001", MembershipType.STANDARD);
        Book book = createBook("ISBN001", "Book A", "Author A", "CS", 2020, 1);

        Loan januaryLoan = new Loan("L001", book, member, LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 19));
        Loan februaryLoan1 = new Loan("L002", book, member, LocalDate.of(2026, 2, 10), LocalDate.of(2026, 2, 24));
        Loan februaryLoan2 = new Loan("L003", book, member, LocalDate.of(2026, 2, 15), LocalDate.of(2026, 3, 1));

        LibraryAnalytics analytics = new LibraryAnalytics(
                List.of(januaryLoan, februaryLoan1, februaryLoan2),
                List.of(member),
                List.of(book)
        );

        Map<Integer, Long> result = analytics.loansPerMonth(2026);

        assertEquals(1, result.get(1));
        assertEquals(2, result.get(2));
    }

    private Member createMember(String id, MembershipType type) {
        return new Member(
                id,
                "Test Member " + id,
                id.toLowerCase() + "@example.com",
                "077000000",
                type,
                LocalDate.now(),
                NotificationChannel.EMAIL
        );
    }

    private Book createBook(String isbn, String title, String author,
                            String genre, int year, int copies) {
        return new Book(
                isbn,
                title,
                author,
                genre,
                year,
                copies,
                copies
        );
    }
}