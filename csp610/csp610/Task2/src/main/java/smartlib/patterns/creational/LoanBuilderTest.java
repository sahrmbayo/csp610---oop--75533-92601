package smartlib.patterns.creational;

import org.junit.jupiter.api.*;
import smartlib.domain.*;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LoanBuilderTest {

    // ── Fixtures ───────────────────────────────────────────────────────────

    private Member standardMember;
    private Member premiumMember;
    private Member studentMember;
    private Book   availableBook;
    private Book   noStockBook;

    @BeforeEach
    void setUp() {
        LoanMetadata.clear();   // reset metadata store between tests

        standardMember = new Member(
                "M001", "Alice Smith", "alice@lib.com", "555-0001",
                MembershipType.STANDARD, LocalDate.now().minusYears(1));

        premiumMember = new Member(
                "M002", "Bob Jones", "bob@lib.com", "555-0002",
                MembershipType.PREMIUM, LocalDate.now().minusYears(2));

        studentMember = new Member(
                "M003", "Carol Lee", "carol@lib.com", "555-0003",
                MembershipType.STUDENT, LocalDate.now().minusMonths(6));

        availableBook = new Book(
                "978-0-13-468599-1", "Clean Code",
                "Robert Martin", "Programming", 2008, 5);

        noStockBook = new Book(
                "978-0-00-000000-0", "Out of Stock",
                "Author X", "Fiction", 2020, 1);
        noStockBook.decrementCopies();   // exhaust the single copy
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Minimal Loan Tests
    // ═══════════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("Minimal loan: mandatory-only build succeeds")
    void minimalLoan_buildSucceeds() {
        Loan loan = new LoanBuilder(standardMember, availableBook).build();

        assertNotNull(loan);
        assertEquals(standardMember,   loan.getMember());
        assertEquals(availableBook,    loan.getBook());
        assertEquals(LoanStatus.ACTIVE, loan.getStatus());
        assertEquals(LocalDate.now(),  loan.getLoanDate());
    }

    @Test
    @DisplayName("Minimal loan: STANDARD gets 14-day due date")
    void minimalLoan_standardMember_14DayDuration() {
        Loan loan = new LoanBuilder(standardMember, availableBook).build();
        assertEquals(LocalDate.now().plusDays(14), loan.getDueDate());
    }

    @Test
    @DisplayName("Minimal loan: PREMIUM gets 28-day due date")
    void minimalLoan_premiumMember_28DayDuration() {
        Loan loan = new LoanBuilder(premiumMember, availableBook).build();
        assertEquals(LocalDate.now().plusDays(28), loan.getDueDate());
    }

    @Test
    @DisplayName("Minimal loan: STUDENT gets 21-day due date")
    void minimalLoan_studentMember_21DayDuration() {
        Loan loan = new LoanBuilder(studentMember, availableBook).build();
        assertEquals(LocalDate.now().plusDays(21), loan.getDueDate());
    }

    @Test
    @DisplayName("Minimal loan: metadata has empty notes and zero renewals")
    void minimalLoan_metadataDefaults() {
        Loan loan = new LoanBuilder(standardMember, availableBook).build();

        LoanMetadata.Meta meta = LoanMetadata.get(loan.getLoanID())
                .orElseThrow(() -> new AssertionError("Metadata not found"));

        assertEquals("", meta.notes());
        assertEquals(0,  meta.renewalCount());
        assertNull(meta.referenceCode());
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Fully-Specified Loan Tests
    // ═══════════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("Full loan: all optional fields stored in metadata")
    void fullLoan_allOptionalFieldsStoredInMetadata() {
        LocalDate customDate = LocalDate.now().minusDays(5);

        Loan loan = new LoanBuilder(standardMember, availableBook)
                .notes("Inter-library loan request")
                .renewalCount(2)
                .referenceCode("ILL-2026-001")
                .loanDate(customDate)
                .build();

        assertEquals(customDate, loan.getLoanDate());
        assertEquals(customDate.plusDays(14), loan.getDueDate());

        LoanMetadata.Meta meta = LoanMetadata.get(loan.getLoanID())
                .orElseThrow(() -> new AssertionError("Metadata not found"));

        assertEquals("Inter-library loan request", meta.notes());
        assertEquals(2,             meta.renewalCount());
        assertEquals("ILL-2026-001", meta.referenceCode());
    }

    @Test
    @DisplayName("Full loan: each build() produces a unique loan ID")
    void fullLoan_uniqueLoanIds() {
        Loan loan1 = new LoanBuilder(standardMember, availableBook).build();
        Loan loan2 = new LoanBuilder(premiumMember,  availableBook).build();

        assertNotEquals(loan1.getLoanID(), loan2.getLoanID());
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Fluent Method Chaining Tests
    // ═══════════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("Fluent API: each setter returns the same builder instance")
    void fluentApi_sameBuilderInstanceReturned() {
        LoanBuilder builder = new LoanBuilder(standardMember, availableBook);

        assertSame(builder, builder.notes("test"));
        assertSame(builder, builder.renewalCount(1));
        assertSame(builder, builder.referenceCode("REF-001"));
        assertSame(builder, builder.loanDate(LocalDate.now()));
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Validation Tests
    // ═══════════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("build() throws IllegalStateException when book has no copies")
    void build_noAvailableCopies_throwsIllegalState() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> new LoanBuilder(standardMember, noStockBook).build());

        assertTrue(ex.getMessage().contains("Out of Stock"));
    }

    @Test
    @DisplayName("renewalCount() throws IllegalArgumentException for negative")
    void renewalCount_negativeValue_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> new LoanBuilder(standardMember, availableBook).renewalCount(-1));
    }

    @Test
    @DisplayName("Constructor throws NullPointerException for null member")
    void constructor_nullMember_throwsNPE() {
        assertThrows(NullPointerException.class,
                () -> new LoanBuilder(null, availableBook));
    }

    @Test
    @DisplayName("Constructor throws NullPointerException for null book")
    void constructor_nullBook_throwsNPE() {
        assertThrows(NullPointerException.class,
                () -> new LoanBuilder(standardMember, null));
    }

    @Test
    @DisplayName("loanDate() throws NullPointerException for null date")
    void loanDate_null_throwsNPE() {
        assertThrows(NullPointerException.class,
                () -> new LoanBuilder(standardMember, availableBook).loanDate(null));
    }

    @Test
    @DisplayName("notes() converts null to empty string")
    void notes_null_convertedToEmptyString() {
        Loan loan = new LoanBuilder(standardMember, availableBook)
                .notes(null)
                .build();

        LoanMetadata.Meta meta = LoanMetadata.get(loan.getLoanID()).orElseThrow();
        assertEquals("", meta.notes());
    }

    // ═══════════════════════════════════════════════════════════════════════
    // MemberBuilder Tests (Q2.1c justification demonstration)
    // ═══════════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("MemberBuilder: minimal build applies correct defaults")
    void memberBuilder_minimal_defaultsApplied() {
        Member m = new MemberBuilder("M010", "Dave", "dave@lib.com").build();

        assertEquals("M010",               m.getMemberID());
        assertEquals("Dave",              m.getName());
        assertEquals("dave@lib.com",      m.getEmail());
        assertEquals("",                  m.getPhone());
        assertEquals(MembershipType.STANDARD, m.getMembershipType());
        assertEquals(LocalDate.now(),     m.getJoinDate());
    }

    @Test
    @DisplayName("MemberBuilder: fully-specified build sets all fields")
    void memberBuilder_fullySpecified_allFieldsSet() {
        LocalDate joined = LocalDate.of(2024, 9, 1);

        Member m = new MemberBuilder("M011", "Eve", "eve@lib.com")
                .phone("555-9999")
                .membershipType(MembershipType.PREMIUM)
                .joinDate(joined)
                .build();

        assertEquals("555-9999",            m.getPhone());
        assertEquals(MembershipType.PREMIUM, m.getMembershipType());
        assertEquals(joined,               m.getJoinDate());
    }

    @Test
    @DisplayName("MemberBuilder: invalid email throws IllegalStateException")
    void memberBuilder_invalidEmail_throwsException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> new MemberBuilder("M012", "Frank", "not-valid").build());

        assertTrue(ex.getMessage().contains("not-valid"));
    }

    @Test
    @DisplayName("MemberBuilder.withAutoId() generates non-null unique IDs")
    void memberBuilder_withAutoId_generatesUniqueIds() {
        Member m1 = MemberBuilder.withAutoId("G1", "g1@lib.com").build();
        Member m2 = MemberBuilder.withAutoId("G2", "g2@lib.com").build();

        assertNotNull(m1.getMemberID());
        assertNotNull(m2.getMemberID());
        assertNotEquals(m1.getMemberID(), m2.getMemberID());
    }
}
