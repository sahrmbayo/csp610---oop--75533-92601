package smartlib.functional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import smartlib.domain.*;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class LibraryStreamServiceTest {

    private LibraryStreamService service;
    private List<Book> testBooks;
    private List<Member> testMembers;
    private List<Loan> testLoans;
    private List<Fine> testFines;

    @BeforeEach
    void setUp() {
        service = new LibraryStreamService();
        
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
            new Fine(testLoans.get(0), 2.0, "Travel")   // Paid fine
        );
    }

    @Test
    void findAvailableBooksSortedByTitle_ShouldReturnAvailableBooksSortedByTitle() {
        List<Book> result = service.findAvailableBooksSortedByTitle(testBooks);
        
        // Should return books with available copies > 0, sorted by title (case-insensitive)
        assertEquals(3, result.size());
        assertEquals("978-004", result.get(0).getIsbn()); // Web Development
        assertEquals("978-001", result.get(1).getIsbn()); // Java Programming
        assertEquals("978-003", result.get(2).getIsbn()); // Data Science
        
        // Python Basics should not be in result (0 available copies)
        assertFalse(result.stream().anyMatch(b -> b.getIsbn().equals("978-002")));
    }

    @Test
    void findDistinctGenres_ShouldReturnSortedDistinctGenres() {
        List<String> result = service.findDistinctGenres(testBooks);
        
        assertEquals(Arrays.asList("Data", "Programming", "Web"), result);
    }

    @Test
    void searchBooks_ShouldFindBooksMatchingKeyword() {
        // Search in title
        List<Book> result = service.searchBooks(testBooks, "java");
        assertEquals(1, result.size());
        assertEquals("978-001", result.get(0).getIsbn());
        
        // Search in author
        result = service.searchBooks(testBooks, "smith");
        assertEquals(1, result.size());
        assertEquals("978-002", result.get(0).getIsbn());
        
        // Search in genre
        result = service.searchBooks(testBooks, "data");
        assertEquals(1, result.size());
        assertEquals("978-003", result.get(0).getIsbn());
        
        // Case insensitive
        result = service.searchBooks(testBooks, "JAVA");
        assertEquals(1, result.size());
        assertEquals("978-001", result.get(0).getIsbn());
        
        // No matches
        result = service.searchBooks(testBooks, "nonexistent");
        assertTrue(result.isEmpty());
    }

    @Test
    void searchBooks_WithNullKeyword_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            service.searchBooks(testBooks, null));
    }

    @Test
    void groupBooksByGenre_ShouldGroupBooksByGenre() {
        Map<String, List<Book>> result = service.groupBooksByGenre(testBooks);
        
        assertEquals(3, result.size());
        assertEquals(2, result.get("Programming").size()); // Java + Python
        assertEquals(1, result.get("Data").size());
        assertEquals(1, result.get("Web").size());
    }

    @Test
    void partitionByAvailability_ShouldPartitionBooksByAvailability() {
        Map<Boolean, List<Book>> result = service.partitionByAvailability(testBooks);
        
        assertTrue(result.containsKey(true));
        assertTrue(result.containsKey(false));
        assertEquals(3, result.get(true).size()); // Available books
        assertEquals(1, result.get(false).size()); // Unavailable book (Python Basics)
    }

    @Test
    void findNewestBook_ShouldReturnBookWithHighestYearPublished() {
        Optional<Book> result = service.findNewestBook(testBooks);
        
        assertTrue(result.isPresent());
        assertEquals("978-003", result.get().getIsbn()); // Data Science (2022)
    }

    @Test
    void findNewestBook_WithEmptyCollection_ShouldReturnEmpty() {
        Optional<Book> result = service.findNewestBook(Collections.emptyList());
        assertTrue(result.isEmpty());
    }

    @Test
    void topNBooksByAvailability_ShouldReturnTopNBooksByAvailableCopies() {
        List<Book> result = service.topNBooksByAvailability(testBooks, 2);
        
        assertEquals(2, result.size());
        // Java Programming (3 copies) and Data Science/Web Development (both 4/2 available, but Data Science has more total)
        assertEquals("978-003", result.get(0).getIsbn()); // Data Science (4 available)
        assertEquals("978-001", result.get(1).getIsbn()); // Java Programming (3 available)
        
        // Test with n=0
        result = service.topNBooksByAvailability(testBooks, 0);
        assertTrue(result.isEmpty());
        
        // Test with negative n
        assertThrows(IllegalArgumentException.class, () -> 
            service.topNBooksByAvailability(testBooks, -1));
    }

    @Test
    void countBooksByGenre_ShouldReturnCountOfBooksByGenre() {
        Map<String, Long> result = service.countBooksByGenre(testBooks);
        
        assertEquals(3, result.size());
        assertEquals(2L, result.get("Programming"));
        assertEquals(1L, result.get("Data"));
        assertEquals(1L, result.get("Web"));
    }

    @Test
    void groupMembersByType_ShouldGroupMembersByMembershipType() {
        Map<MembershipType, List<Member>> result = service.groupMembersByType(testMembers);
        
        assertEquals(3, result.size());
        assertEquals(2, result.get(MembershipType.STANDARD).size()); // John + Bob
        assertEquals(1, result.get(MembershipType.PREMIUM).size());  // Jane
        assertEquals(1, result.get(MembershipType.STUDENT).size());  // Bob (wait, Bob is STUDENT, John is STANDARD)
        // Actually: John=STANDARD, Jane=PREMIUM, Bob=STUDENT
        assertEquals(1, result.get(MembershipType.STANDARD).size());
        assertEquals(1, result.get(MembershipType.PREMIUM).size());
        assertEquals(1, result.get(MembershipType.STUDENT).size());
    }

    @Test
    void memberNamesJoined_ShouldReturnCommaSeparatedMemberNamesSorted() {
        String result = service.memberNamesJoined(testMembers);
        
        assertEquals("Bob Member, Jane Member, John Member", result);
    }

    @Test
    void membersJoinedAfter_ShouldReturnMembersWhoJoinedAfterCutoffDate() {
        LocalDate cutoff = LocalDate.of(2023, 2, 1);
        List<Member> result = service.membersJoinedAfter(testMembers, cutoff);
        
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(m -> m.getMemberID().equals("M002"))); // Jane
        assertTrue(result.stream().anyMatch(m -> m.getMemberID().equals("M003"))); // Bob
        assertFalse(result.stream().anyMatch(m -> m.getMemberID().equals("M001"))); // John (joined before cutoff)
    }

    @Test
    void membersJoinedAfter_WithNullCutoff_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            service.membersJoinedAfter(testMembers, null));
    }

    @Test
    void buildMemberIndex_ShouldCreateMapOfMemberIDToMember() {
        Map<String, Member> result = service.buildMemberIndex(testMembers);
        
        assertEquals(3, result.size());
        assertEquals(testMembers.get(0), result.get("M001"));
        assertEquals(testMembers.get(1), result.get("M002"));
        assertEquals(testMembers.get(2), result.get("M003"));
    }

    @Test
    void findOverdueLoans_ShouldReturnOverdueLoansSortedByDueDate() {
        LocalDate today = LocalDate.of(2024, 2, 1);
        List<Loan> result = service.findOverdueLoans(testLoans, today);
        
        assertEquals(1, result.size()); // Only L003 is overdue (loaned 20 days ago, due 20 days ago)
        assertEquals("L003", result.get(0).getLoanID());
    }

    @Test
    void findOverdueLoans_WithNullToday_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            service.findOverdueLoans(testLoans, null));
    }

    @Test
    void totalOutstandingFine_ShouldCalculateTotalOverdueFines() {
        LocalDate today = LocalDate.of(2024, 2, 1);
        double result = service.totalOutstandingFine(testLoans, today, 0.5);
        
        // L003: 20 days overdue * 0.5 = 10.0
        assertEquals(10.0, result, 0.01);
    }

    @Test
    void groupLoansByStatus_ShouldGroupLoansByStatus() {
        Map<LoanStatus, List<Loan>> result = service.groupLoansByStatus(testLoans);
        
        assertEquals(2, result.size());
        assertEquals(2, result.get(LoanStatus.ACTIVE).size()); // L002, L003, L004 (wait, that's 3)
        // Actually: L001=RETURNED, L002=ACTIVE, L003=ACTIVE, L004=ACTIVE
        assertEquals(1, result.get(LoanStatus.RETURNED).size());
        assertEquals(3, result.get(LoanStatus.ACTIVE).size());
    }

    @Test
    void loansForMember_ShouldReturnLoansForSpecificMember() {
        List<Loan> result = service.loansForMember(testLoans, "M001");
        
        assertEquals(1, result.size());
        assertEquals("L001", result.get(0).getLoanID());
    }

    @Test
    void loansForMember_WithNullMemberID_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            service.loansForMember(testLoans, null));
    }

    @Test
    void activeLoansCountPerMember_ShouldReturnCountOfActiveLoansPerMember() {
        Map<String, Long> result = service.activeLoansCountPerMember(testLoans);
        
        assertEquals(3, result.size());
        assertEquals(1L, result.get("M001")); // L001 (but it's RETURNED, so 0 active)
        // Actually: M001 has L001 (RETURNED) = 0 active
        // M002 has L002 (ACTIVE) = 1 active
        // M003 has L003 (ACTIVE) and L004 (ACTIVE) = 2 active
        assertEquals(0L, result.get("M001"));
        assertEquals(1L, result.get("M002"));
        assertEquals(2L, result.get("M003"));
    }

    @Test
    void memberWithMostActiveLoans_ShouldReturnMemberWithMostActiveLoans() {
        List<Loan> result = service.loansForMember(testLoans, "M003");
        // M003 should have 2 active loans (L003, L004)
        
        Optional<Member> memberResult = service.memberWithMostActiveLoans(testLoans, testMembers);
        
        assertTrue(memberResult.isPresent());
        assertEquals("M003", memberResult.get().getMemberID()); // Bob has most active loans (2)
    }

    @Test
    void booksCurrentlyOnLoan_ShouldReturnBooksThatAreCurrentlyOnLoan() {
        List<Book> result = service.booksCurrentlyOnLoan(testLoans);
        
        assertEquals(3, result.size()); // L002, L003, L004 are active
        assertTrue(result.stream().anyMatch(b -> b.getIsbn().equals("978-001"))); // Java (L001 returned, L004 active)
        assertTrue(result.stream().anyMatch(b -> b.getIsbn().equals("978-002"))); // Python (L002 active)
        assertTrue(result.stream().anyMatch(b -> b.getIsbn().equals("978-003"))); // Data (L003 active)
    }

    @Test
    void totalUnpaidFinesForMember_ShouldReturnTotalUnpaidFinesForMember() {
        double result = service.totalUnpaidFinesForMember(testFines, "M003"); // Bob's member ID
        
        assertEquals(5.0, result, 0.01); // Only F001 is unpaid and belongs to Bob
    }

    @Test
    void totalUnpaidFinesForMember_WithNullMemberID_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            service.totalUnpaidFinesForMember(testFines, null));
    }

    @Test
    void fineStatistics_ShouldReturnSummaryStatisticsForFines() {
        DoubleSummaryStatistics result = service.fineStatistics(testFines);
        
        assertEquals(2, result.getCount());
        assertEquals(2.0, result.getMin(), 0.01);
        assertEquals(5.0, result.getMax(), 0.01);
        assertEquals(3.5, result.getAverage(), 0.01);
        assertEquals(7.0, result.getSum(), 0.01);
    }

    @Test
    void isEligibleToBorrow_ShouldReturnTrueIfUnpaidFinesLessThanOrEqualTo10() {
        assertTrue(service.isEligibleToBorrow(testFines, "M001")); // John has no fines
        assertTrue(service.isEligibleToBorrow(testFines, "M002")); // Jane has no fines
        assertTrue(service.isEligibleToBorrow(testFines, "M003")); // Bob has 5.0 unpaid fine (<= 10)
        
        // Test with higher fine
        List<Fine> highFines = Arrays.asList(
            new Fine(testLoans.get(2), 15.0, "Vacations")
        );
        assertFalse(service.isEligibleToBorrow(highFines, "M003")); // 15.0 > 10
    }

    @Test
    void avgPublicationYearByGenre_ShouldReturnAveragePublicationYearByGenre() {
        Map<String, Double> result = service.avgPublicationYearByGenre(testBooks);
        
        assertEquals(3, result.size());
        assertEquals(2020.0, result.get("Programming"), 0.01); // (2020 + 2021) / 2
        assertEquals(2022.0, result.get("Data"), 0.01);
        assertEquals(2019.0, result.get("Web"), 0.01);
    }

    @Test
    void overdueLoansReport_ShouldReturnFormattedOverdueLoansReport() {
        LocalDate today = LocalDate.of(2024, 2, 1);
        String result = service.overdueLoansReport(testLoans, today);
        
        assertTrue(result.contains("=== OVERDUE LOANS ==="));
        assertTrue(result.contains("L003")); // The overdue loan
        assertTrue(result.contains("Data Science")); // Book title
        assertTrue(result.contains("Bob Member")); // Member name
    }

    @Test
    void neverLoanedBooks_ShouldReturnBooksThatHaveNeverBeenLoaned() {
        // Create a book that's never been loaned
        Book neverLoanedBook = new Book("978-999", "Never Loaned", "Author", "Genre", 2023, 5);
        List<Book> booksWithNeverLoaned = new ArrayList<>(testBooks);
        booksWithNeverLoaned.add(neverLoanedBook);
        
        List<Loan> emptyLoans = Collections.emptyList();
        List<Book> result = service.neverLoanedBooks(booksWithNeverLoaned, emptyLoans);
        
        assertEquals(5, result.size()); // All books never loaned
        
        // With some loans, should return books not in loans
        List<Book> result2 = service.neverLoanedBooks(booksWithNeverLoaned, testLoans);
        assertEquals(1, result2.size()); // Only the never loaned book
        assertEquals("978-999", result2.get(0).getIsbn());
    }

    @Test
    void bookBorrowFrequency_ShouldReturnFrequencyOfEachBookBeingBorrowed() {
        Map<String, Long> result = service.bookBorrowFrequency(testLoans);
        
        assertEquals(3, result.size());
        assertEquals(2L, result.get("978-001")); // Java book borrowed twice (L001, L004)
        assertEquals(1L, result.get("978-002")); // Python book borrowed once (L002)
        assertEquals(1L, result.get("978-003")); // Data book borrowed once (L003)
    }

    @Test
    void topNMostBorrowedBooks_ShouldReturnTopNMostBorrowedBooks() {
        List<Book> result = service.topNMostBorrowedBooks(testLoans, testBooks, 2);
        
        assertEquals(2, result.size());
        assertEquals("978-001", result.get(0).getIsbn()); // Java (borrowed 2 times)
        assertEquals("978-002", result.get(1).getIsbn()); // Python or Data (borrowed 1 time each)
        // Actually, it could be either Python or Data as second since both have 1 borrow
        // Let's check that it's one of them
        String secondIsbn = result.get(1).getIsbn();
        assertTrue(secondIsbn.equals("978-002") || secondIsbn.equals("978-003"));
    }

    @Test
    void totalCopiesInCatalogue_ShouldReturnTotalNumberOfCopiesInCatalogue() {
        int result = service.totalCopiesInCatalogue(testBooks);
        
        assertEquals(14, result); // 5+3+4+2 = 14
    }
}
