package smartlib.patterns.creational;

import org.junit.jupiter.api.Test;
import smartlib.domain.Book;
import smartlib.domain.Loan;
import smartlib.domain.Member;
import smartlib.domain.MembershipType;
import smartlib.domain.NotificationChannel;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LoanBuilderTest {

    @Test
    void shouldBuildMinimalLoan() {
        Member member = new Member(
                "M001",
                "Sahr Mbayo",
                "sahr@example.com",
                "077000000",
                MembershipType.STANDARD,
                LocalDate.now(),
                NotificationChannel.EMAIL
        );

        Book book = new Book(
                "ISBN001",
                "Object-Oriented Programming",
                "A. J. Fofanah",
                "Computer Science",
                2026,
                2,
                2
        );

        Loan loan = new LoanBuilder(member, book).build();

        assertNotNull(loan.loanID());
        assertEquals(member, loan.member());
        assertEquals(book, loan.book());
        assertEquals("", loan.notes());
        assertEquals(0, loan.renewalCount());
        assertNull(loan.referenceCode());
    }

    @Test
    void shouldBuildFullySpecifiedLoan() {
        Member member = new Member(
                "M002",
                "Aminata Kamara",
                "aminata@example.com",
                "076000000",
                MembershipType.STUDENT,
                LocalDate.now(),
                NotificationChannel.SMS
        );

        Book book = new Book(
                "ISBN002",
                "Java Programming",
                "Joshua Bloch",
                "Programming",
                2018,
                3,
                3
        );

        Loan loan = new LoanBuilder(member, book)
                .notes("Student requested extended reading support.")
                .renewalCount(1)
                .referenceCode("REF-2026-001")
                .build();

        assertEquals("Student requested extended reading support.", loan.notes());
        assertEquals(1, loan.renewalCount());
        assertEquals("REF-2026-001", loan.referenceCode());
    }

    @Test
    void shouldRejectNegativeRenewalCount() {
        Member member = new Member(
                "M003",
                "Mohamed Conteh",
                "mohamed@example.com",
                "088000000",
                MembershipType.PREMIUM,
                LocalDate.now(),
                NotificationChannel.EMAIL
        );

        Book book = new Book(
                "ISBN003",
                "Clean Architecture",
                "Robert Martin",
                "Software Engineering",
                2017,
                1,
                1
        );

        assertThrows(IllegalArgumentException.class, () -> {
            new LoanBuilder(member, book).renewalCount(-1);
        });
    }
}