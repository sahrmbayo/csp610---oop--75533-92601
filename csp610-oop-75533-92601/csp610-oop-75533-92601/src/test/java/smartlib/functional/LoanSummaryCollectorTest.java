package smartlib.functional;

import org.junit.jupiter.api.Test;
import smartlib.domain.Book;
import smartlib.domain.Loan;
import smartlib.domain.Member;
import smartlib.domain.MembershipType;
import smartlib.domain.NotificationChannel;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LoanSummaryCollectorTest {

    @Test
    void shouldCollectLoansIntoLoanSummary() {
        Member standardMember = createMember("M001", MembershipType.STANDARD);
        Member studentMember = createMember("M002", MembershipType.STUDENT);

        standardMember.addFine(5.00);
        studentMember.addFine(2.50);

        Book book = new Book(
                "ISBN001",
                "Java Programming",
                "Joshua Bloch",
                "Programming",
                2018,
                3,
                3
        );

        Loan loan1 = new Loan(
                "L001",
                book,
                standardMember,
                LocalDate.of(2026, 1, 10),
                LocalDate.of(2026, 1, 24)
        );

        Loan loan2 = new Loan(
                "L002",
                book,
                studentMember,
                LocalDate.of(2026, 2, 5),
                LocalDate.of(2026, 2, 26)
        );

        Loan loan3 = new Loan(
                "L003",
                book,
                standardMember,
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 3, 15)
        );

        LoanSummary summary = List.of(loan1, loan2, loan3)
                .stream()
                .collect(new LoanSummaryCollector());

        assertEquals(3, summary.totalCount());
        assertEquals(12.50, summary.totalOutstandingFines());
        assertEquals(LocalDate.of(2026, 3, 1), summary.mostRecentLoanDate());
        assertEquals(2, summary.breakdown().get(MembershipType.STANDARD));
        assertEquals(1, summary.breakdown().get(MembershipType.STUDENT));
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
}