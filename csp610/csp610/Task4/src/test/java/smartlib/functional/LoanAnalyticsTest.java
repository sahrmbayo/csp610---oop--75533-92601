package smartlib.functional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import smartlib.domain.*;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class LoanAnalyticsTest {

    private LoanAnalytics analytics;
    private List<Book> testBooks;
    private List<Member> testMembers;
    private List<Loan> testLoans;
    private List<Fine> testFines;

    @BeforeEach
    void setUp() {
        analytics = new LoanAnalytics();
        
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
            new Loan("L001", testBooks.get(0), testMembers.get(0), loanDate, dueDate),
            new Loan("L002", testBooks.get(1), testMembers.get(1), loanDate, dueDate),
            new Loan("L003", testBooks.get(2), testMembers.get(2), loanDate.minusDays(20), dueDate.minusDays(20)), // Overdue
            new Loan("L004", testBooks.get(0), testMembers.get(2), loanDate, dueDate)
        );
        
        // Create test fines
        testFines = Arrays.asList(
            new Fine(testLoans.get(2), 5.0, "Rent"), // Unpaid fine for overdue loan
            new Fine(testLoans.get(0), 2.0, "School Fees")   // Paid fine
        );
    }

    @Test
    void groupByMembershipThenStatus_ShouldGroupLoansByMembershipTypeThenStatus() {
        Map<MembershipType, Map<LoanStatus, List<Loan>>> result = analytics.groupByMembershipThenStatus(testLoans);
        
        assertEquals(3, result.size());
        assertEquals(1, result.get(MembershipType.STANDARD).get(LoanStatus.RETURNED).size()); // John's returned loan
        assertEquals(1, result.get(MembershipType.PREMIUM).get(LoanStatus.ACTIVE).size());   // Jane's active loan
        assertEquals(2, result.get(MembershipType.STUDENT).get(LoanStatus.ACTIVE).size());   // Bob's two active loans
    }

    @Test
    void totalFinePerMember_ShouldCalculateTotalFinePerMemberForOverdueLoans() {
        LocalDate today = LocalDate.of(2024, 2, 1);
        Map<String, Double> result = analytics.totalFinePerMember(testLoans, today);
        
        assertEquals(1, result.size());
        assertEquals("M003", result.keySet().iterator().next()); // Bob's member ID
        assertEquals(10.0, result.get("M003"), 0.01); // 20 days overdue * 0.5 = 10.0
    }

    @Test
    void totalFinePerMember_WithNullToday_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            analytics.totalFinePerMember(testLoans, null));
    }

    @Test
    void uniqueBorrowersPerGenre_ShouldReturnCountOfUniqueBorrowersPerGenre() {
        Map<String, Long> result = analytics.uniqueBorrowersPerGenre(testLoans);
        
        assertEquals(3, result.size());
        assertEquals(2L, result.get("Programming")); // John and Jane borrowed Java/Python books
        assertEquals(1L, result.get("Data"));        // Bob borrowed Data book
        assertEquals(1L, result.get("Web"));         // Bob borrowed Web book
    }

    @Test
    void fineStatsByMembershipType_ShouldReturnFineStatisticsByMembershipType() {
        LocalDate today = LocalDate.of(2024, 2, 1);
        Map<String, DoubleSummaryStatistics> result = analytics.fineStatsByMembershipType(testLoans, today);
        
        assertEquals(1, result.size());
        assertTrue(result.containsKey("STUDENT")); // Bob's membership type
        DoubleSummaryStatistics stats = result.get("STUDENT");
        assertEquals(1, stats.getCount());
        assertEquals(10.0, stats.getSum(), 0.01);
        assertEquals(10.0, stats.getMin(), 0.01);
        assertEquals(10.0, stats.getMax(), 0.01);
        assertEquals(10.0, stats.getAverage(), 0.01);
    }

    @Test
    void fineStatsByMembershipType_WithNullToday_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            analytics.fineStatsByMembershipType(testLoans, null));
    }

    @Test
    void overdueLoansOlderThanDays_ShouldReturnOverdueLoansOlderThanSpecifiedDays() {
        LocalDate today = LocalDate.of(2024, 2, 1);
        List<Loan> result = analytics.overdueLoansOlderThanDays(testLoans, today, 10);
        
        assertEquals(1, result.size()); // L003 is 20 days overdue, which is > 10
        assertEquals("L003", result.get(0).getLoanID());
        
        // Test with days=15
        result = analytics.overdueLoansOlderThanDays(testLoans, today, 15);
        assertEquals(1, result.size()); // Still L003
        
        // Test with days=25
        result = analytics.overdueLoansOlderThanDays(testLoans, today, 25);
        assertTrue(result.isEmpty()); // No loans overdue > 25 days
    }

    @Test
    void overdueLoansOlderThanDays_WithNullToday_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            analytics.overdueLoansOlderThanDays(testLoans, null, 10));
    }

    @Test
    void mostActiveMember_ShouldReturnMemberWithMostActiveLoans() {
        Optional<Map.Entry<String, Long>> result = analytics.mostActiveMember(testLoans);
        
        assertTrue(result.isPresent());
        assertEquals("M003", result.get().getKey()); // Bob has 2 active loans
        assertEquals(2L, result.get().getValue());
    }

    @Test
    void mostActiveMember_WithNoActiveLoans_ShouldReturnEmpty() {
        List<Loan> returnedLoans = Arrays.asList(
            new Loan("L001", testBooks.get(0), testMembers.get(0), 
                    LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 15)
            )
        );
        
        Optional<Map.Entry<String, Long>> result = analytics.mostActiveMember(returnedLoans);
        assertTrue(result.isEmpty());
    }

    @Test
    void bookBorrowFrequency_ShouldReturnFrequencyOfEachBookBeingBorrowed() {
        Map<String, Long> result = analytics.bookBorrowFrequency(testLoans);
        
        assertEquals(3, result.size());
        assertEquals(2L, result.get("978-001")); // Java book borrowed twice (L001, L004)
        assertEquals(1L, result.get("978-002")); // Python book borrowed once (L002)
        assertEquals(1L, result.get("978-003")); // Data book borrowed once (L003)
    }

    @Test
    void topNMostBorrowedBooks_ShouldReturnTopNMostBorrowedBooks() {
        List<Book> result = analytics.topNMostBorrowedBooks(testLoans, testBooks, 2);
        
        assertEquals(2, result.size());
        assertEquals("978-001", result.get(0).getIsbn()); // Java (borrowed 2 times)
        // Second could be either Python or Data (both borrowed 1 time)
        String secondIsbn = result.get(1).getIsbn();
        assertTrue(secondIsbn.equals("978-002") || secondIsbn.equals("978-003"));
    }

    @Test
    void topNMostBorrowedBooks_WithTopNGreaterThanAvailableBooks_ShouldReturnAllBooks() {
        List<Book> result = analytics.topNMostBorrowedBooks(testLoans, testBooks, 10);
        
        assertEquals(3, result.size()); // Only 3 books have been borrowed
    }

    @Test
    void neverLoanedBooks_ShouldReturnBooksThatHaveNeverBeenLoaned() {
        // Create a book that's never been loaned
        Book neverLoanedBook = new Book("978-999", "Never Loaned", "Author", "Genre", 2023, 5);
        List<Book> booksWithNeverLoaned = new ArrayList<>(testBooks);
        booksWithNeverLoaned.add(neverLoanedBook);
        
        List<Book> result = analytics.neverLoanedBooks(booksWithNeverLoaned, testLoans);
        
        assertEquals(1, result.size()); // Only the never loaned book
        assertEquals("978-999", result.get(0).getIsbn());
    }

    @Test
    void averageLoanDurationDays_ShouldReturnAverageLoanDurationForReturnedLoans() {
        double result = analytics.averageLoanDurationDays(testLoans);
        
        // Only L001 is returned: loaned Jan 1, returned Jan 10 = 9 days
        assertEquals(9.0, result, 0.01);
    }

    @Test
    void averageLoanDurationDays_WithNoReturnedLoans_ShouldReturnZero() {
        List<Loan> activeLoans = Arrays.asList(
            new Loan("L001", testBooks.get(0), testMembers.get(0), 
                    LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 15))
        );
        
        double result = analytics.averageLoanDurationDays(activeLoans);
        assertEquals(0.0, result, 0.01);
    }

    @Test
    void booksBorrowedByMember_ShouldReturnMapOfMemberIDToListOfBorrowedBooks() {
        Map<String, List<Book>> result = analytics.booksBorrowedByMember(testLoans);
        
        assertEquals(3, result.size());
        assertEquals(1, result.get("M001").size()); // John borrowed 1 book
        assertEquals(1, result.get("M002").size()); // Jane borrowed 1 book
        assertEquals(2, result.get("M003").size()); // Bob borrowed 2 books
    }

    @Test
    void loanCountByYear_ShouldReturnCountOfLoansByYear() {
        Map<Integer, Long> result = analytics.loanCountByYear(testLoans);
        
        assertEquals(1, result.size());
        assertEquals(4L, result.get(2024)); // All 4 loans in 2024
    }

    @Test
    void membersEligibleToBorrow_ShouldReturnMembersWithUnpaidFinesLessThanOrEqualTo10() {
        List<Member> result = analytics.membersEligibleToBorrow(testMembers, testFines);
        
        assertEquals(3, result.size()); // All members eligible (Bob has 5.0 unpaid fine <= 10)
        
        // Test with higher fine making Bob ineligible
        List<Fine> highFines = Arrays.asList(
            new Fine(testLoans.get(2), 15.0, "Rent")
        );
        
        result = analytics.membersEligibleToBorrow(testMembers, highFines);
        assertEquals(2, result.size()); // John and Jane eligible, Bob not
        assertFalse(result.stream().anyMatch(m -> m.getMemberID().equals("M003")));
    }

    @Test
    void mostRecentlyBorrowedBook_ShouldReturnMostRecentlyBorrowedBook() {
        Optional<Book> result = analytics.mostRecentlyBorrowedBook(testLoans);
        
        assertTrue(result.isPresent());
        // All loans have same date, so it depends on implementation details of stream max
        // But it should be one of the books
        String isbn = result.get().getIsbn();
        assertTrue(Arrays.asList("978-001", "978-002", "978-003", "978-004").contains(isbn));
    }

    @Test
    void totalFineRevenue_ShouldReturnTotalAmountOfPaidFines() {
        double result = analytics.totalFineRevenue(testFines);
        
        assertEquals(2.0, result, 0.01); // Only F002 is paid (2.0)
    }

    @Test
    void loanStatusDistribution_ShouldReturnCountOfLoansByStatus() {
        Map<LoanStatus, Long> result = analytics.loanStatusDistribution(testLoans);
        
        assertEquals(2, result.size());
        assertEquals(1L, result.get(LoanStatus.RETURNED)); // L001
        assertEquals(3L, result.get(LoanStatus.ACTIVE));   // L002, L003, L004
    }

    @Test
    void memberIdsSortedByTotalFineDesc_ShouldReturnMemberIdsSortedByTotalFineDescending() {
        LocalDate today = LocalDate.of(2024, 2, 1);
        List<String> result = analytics.memberIdsSortedByTotalFineDesc(testLoans, today);
        
        assertEquals(1, result.size());
        assertEquals("M003", result.get(0)); // Bob has the highest fine (10.0)
    }

    @Test
    void memberIdsSortedByTotalFineDesc_WithNullToday_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            analytics.memberIdsSortedByTotalFineDesc(testLoans, null));
    }

    @Test
    void avgPublicationYearByGenre_ShouldReturnAveragePublicationYearByGenre() {
        Map<String, Double> result = analytics.avgPublicationYearByGenre(testBooks);
        
        assertEquals(3, result.size());
        assertEquals(2020.0, result.get("Programming"), 0.01); // (2020 + 2021) / 2
        assertEquals(2022.0, result.get("Data"), 0.01);
        assertEquals(2019.0, result.get("Web"), 0.01);
    }

    @Test
    void countLoansInDateRange_ShouldReturnCountOfLoansWithinDateRange() {
        LocalDate from = LocalDate.of(2024, 1, 1);
        LocalDate to = LocalDate.of(2024, 1, 31);
        long result = analytics.countLoansInDateRange(testLoans, from, to);
        
        assertEquals(4, result); // All loans in January 2024
        
        // Test with narrower range
        from = LocalDate.of(2024, 1, 1);
        to = LocalDate.of(2024, 1, 5);
        result = analytics.countLoansInDateRange(testLoans, from, to);
        assertEquals(0, result); // No loans in first 5 days of January
    }

    @Test
    void countLoansInDateRange_WithNullFrom_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            analytics.countLoansInDateRange(testLoans, null, LocalDate.of(2024, 1, 31)));
    }

    @Test
    void countLoansInDateRange_WithNullTo_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            analytics.countLoansInDateRange(testLoans, LocalDate.of(2024, 1, 1), null));
    }
}
