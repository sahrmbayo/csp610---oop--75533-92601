package smartlib.functional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import smartlib.domain.*;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ReportGeneratorTest {

    private ReportGenerator reportGenerator;
    private List<Book> testBooks;
    private List<Member> testMembers;
    private List<Loan> testLoans;
    private List<Fine> testFines;

    @BeforeEach
    void setUp() {
        reportGenerator = new ReportGenerator();
        
        // Create test books
        testBooks = Arrays.asList(
            new Book("978-001", "Java Programming", "John Doe", "Programming", 2020, 5),
            new Book("978-002", "Python Basics", "Jane Smith", "Programming", 2021, 3),
            new Book("978-003", "Data Science", "Bob Johnson", "Data", 2022, 4),
            new Book("978-004", "Web Development", "Alice Brown", "Web", 2019, 2)
        );
        
        // Create test members
        testMembers = Arrays.asList(
            new Member("M001", "John Member", MembershipType.STANDARD),
            new Member("M002", "Jane Member", MembershipType.PREMIUM),
            new Member("M003", "Bob Member", MembershipType.STUDENT)
        );
        
        // Create test loans
        LocalDate loanDate = LocalDate.of(2024, 1, 1);
        LocalDate dueDate = LocalDate.of(2024, 1, 15);
        LocalDate returnDate = LocalDate.of(2024, 1, 10);
        
        testLoans = Arrays.asList(
            new Loan("L001", testBooks.get(0), testMembers.get(0), loanDate, dueDate, returnDate, LoanStatus.RETURNED),
            new Loan("L002", testBooks.get(1), testMembers.get(1), loanDate, dueDate, null, LoanStatus.ACTIVE),
            new Loan("L003", testBooks.get(2), testMembers.get(2), loanDate.minusDays(20), dueDate.minusDays(20), null, LoanStatus.ACTIVE), // Overdue
            new Loan("L004", testBooks.get(0), testMembers.get(2), loanDate, dueDate, null, LoanStatus.ACTIVE)
        );
        
        // Create test fines
        testFines = Arrays.asList(
            new Fine("F001", testLoans.get(2), 5.0, LocalDate.of(2024, 2, 1), false), // Unpaid fine for overdue loan
            new Fine("F002", testLoans.get(0), 2.0, LocalDate.of(2024, 1, 20), true)   // Paid fine
        );
    }

    @Test
    void overdueLoansReport_ShouldGenerateCorrectReport() {
        LocalDate today = LocalDate.of(2024, 2, 1);
        String result = reportGenerator.overdueLoansReport(testLoans, today);
        
        assertTrue(result.contains("OVERDUE LOANS REPORT"));
        assertTrue(result.contains("L003")); // The overdue loan
        assertTrue(result.contains("Data Science")); // Book title
        assertTrue(result.contains("Bob Member")); // Member name
        assertTrue(result.contains("$10.00")); // Fine amount (20 days * 0.5)
        assertTrue(result.contains("20 days")); // Days overdue
    }

    @Test
    void overdueLoansReport_WithNoOverdueLoans_ShouldReturnAppropriateMessage() {
        LocalDate today = LocalDate.of(2024, 1, 10); // Before any loans are overdue
        String result = reportGenerator.overdueLoansReport(testLoans, today);
        
        assertTrue(result.contains("No overdue loans."));
    }

    @Test
    void memberSummaryReport_ShouldGenerateCorrectReport() {
        LocalDate today = LocalDate.of(2024, 2, 1);
        String result = reportGenerator.memberSummaryReport(testMembers, testLoans, testFines, today);
        
        assertTrue(result.contains("MEMBER SUMMARY REPORT"));
        assertTrue(result.contains("M001")); // John
        assertTrue(result.contains("M002")); // Jane
        assertTrue(result.contains("M003")); // Bob
        assertTrue(result.contains("John Member"));
        assertTrue(result.contains("Jane Member"));
        assertTrue(result.contains("Bob Member"));
    }

    @Test
    void catalogueReport_ShouldGenerateCorrectReport() {
        String result = reportGenerator.catalogueReport(testBooks);
        
        assertTrue(result.contains("CATALOGUE REPORT"));
        assertTrue(result.contains("978-001"));
        assertTrue(result.contains("Java Programming"));
        assertTrue(result.contains("John Doe"));
        assertTrue(result.contains("Programming"));
        assertTrue(result.contains("3/5")); // Available/Total copies
    }

    @Test
    void finesReport_ShouldGenerateCorrectReport() {
        LocalDate today = LocalDate.of(2024, 2, 1);
        String result = reportGenerator.finesReport(testFines, today);
        
        assertTrue(result.contains("FINES REPORT"));
        assertTrue(result.contains("F001"));
        assertTrue(result.contains("F002"));
        assertTrue(result.contains("Bob Member")); // For F001
        assertTrue(result.contains("John Member")); // For F002
        assertTrue(result.contains("$5.00")); // F001 amount
        assertTrue(result.contains("$2.00")); // F002 amount
        assertTrue(result.contains("UNPAID")); // F001 status
        assertTrue(result.contains("PAID"));   // F002 status
    }

    @Test
    void topBorrowedBooksReport_ShouldGenerateCorrectReport() {
        String result = reportGenerator.topBorrowedBooksReport(testLoans, testBooks, 2);
        
        assertTrue(result.contains("TOP 2 MOST BORROWED BOOKS"));
        assertTrue(result.contains("978-001")); // Java book (borrowed 2 times)
        assertTrue(result.contains("Java Programming"));
        assertTrue(result.contains("John Doe"));
        assertTrue(result.contains("2 borrows")); // Java book borrowed twice
    }

    @Test
    void loanActivityByYearReport_ShouldGenerateCorrectReport() {
        String result = reportGenerator.loanActivityByYearReport(testLoans);
        
        assertTrue(result.contains("LOAN ACTIVITY BY YEAR"));
        assertTrue(result.contains("2024")); // All loans in 2024
        assertTrue(result.contains("4"));    // 4 loans total
    }

    @Test
    void membershipTypeDistributionReport_ShouldGenerateCorrectReport() {
        String result = reportGenerator.membershipTypeDistributionReport(testMembers);
        
        assertTrue(result.contains("MEMBERSHIP TYPE DISTRIBUTION"));
        assertTrue(result.contains("STANDARD"));
        assertTrue(result.contains("PREMIUM"));
        assertTrue(result.contains("STUDENT"));
        assertTrue(result.contains("1")); // Each type has 1 member
        assertTrue(result.contains("33.3%")); // Approximately 33.3% each
    }

    @Test
    void genrePopularityReport_ShouldGenerateCorrectReport() {
        String result = reportGenerator.genrePopularityReport(testLoans);
        
        assertTrue(result.contains("GENRE POPULARITY REPORT"));
        assertTrue(result.contains("Programming")); // Most popular (3 loans: L001, L002, L004)
        assertTrue(result.contains("Data"));        // 1 loan (L003)
        assertTrue(result.contains("Web"));         // 1 loan (L004)
        assertTrue(result.contains("3 loans"));     // Programming genre
        assertTrue(result.contains("1 loan"));      // Data genre
        assertTrue(result.contains("1 loan"));      // Web genre
    }

    @Test
    void neverLoanedBooksReport_ShouldGenerateCorrectReport() {
        // Create a book that's never been loaned
        Book neverLoanedBook = new Book("978-999", "Never Loaned", "Author", "Genre", 2023, 5, 5);
        List<Book> booksWithNeverLoaned = new ArrayList<>(testBooks);
        booksWithNeverLoaned.add(neverLoanedBook);
        
        String result = reportGenerator.neverLoanedBooksReport(booksWithNeverLoaned, testLoans);
        
        assertTrue(result.contains("NEVER-LOANED BOOKS REPORT"));
        assertTrue(result.contains("978-999"));
        assertTrue(result.contains("Never Loaned"));
        assertTrue(result.contains("Author"));
        assertTrue(result.contains("Genre"));
        assertTrue(result.contains("Total never loaned: 1"));
    }

    @Test
    void neverLoanedBooksReport_WithAllBooksLoaned_ShouldReturnAppropriateMessage() {
        String result = reportGenerator.neverLoanedBooksReport(testBooks, testLoans);
        
        assertTrue(result.contains("All books have been borrowed at least once."));
    }

    @Test
    void constructor_ShouldCreateInstanceWithDefaultLoanAnalytics() {
        ReportGenerator generator = new ReportGenerator();
        assertNotNull(generator);
    }

    @Test
    void constructor_ShouldCreateInstanceWithProvidedLoanAnalytics() {
        LoanAnalytics analytics = new LoanAnalytics();
        ReportGenerator generator = new ReportGenerator(analytics);
        assertNotNull(generator);
    }

    @Test
    void constructor_WithNullLoanAnalytics_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            new ReportGenerator((LoanAnalytics) null));
    }
}
