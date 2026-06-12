package smartlib.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class FineCalculationTest {

    @Test
    void overdueReturnShouldGenerateFineOfFiftyCentsPerDay() {
        Repository<Loan, String> loanRepository =
                new InMemoryRepository<>(Loan::loanID);

        LoanService loanService = new DefaultLoanService(loanRepository);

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
                1,
                0
        );

        LocalDate loanDate = LocalDate.now().minusDays(20);
        LocalDate dueDate = LocalDate.now().minusDays(5);

        Loan loan = new Loan(
                "L001",
                book,
                member,
                loanDate,
                dueDate
        );

        loanRepository.save(loan);

        loanService.returnLoan("L001");

        assertEquals(2.50, member.outstandingFine());
        assertEquals(1, book.getAvailableCopies());
        assertEquals(LoanStatus.RETURNED, loan.status());
    }

    @Test
    void returnBeforeDueDateShouldNotGenerateFine() {
        Repository<Loan, String> loanRepository =
                new InMemoryRepository<>(Loan::loanID);

        LoanService loanService = new DefaultLoanService(loanRepository);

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
                1,
                0
        );

        LocalDate loanDate = LocalDate.now();
        LocalDate dueDate = LocalDate.now().plusDays(7);

        Loan loan = new Loan(
                "L002",
                book,
                member,
                loanDate,
                dueDate
        );

        loanRepository.save(loan);

        loanService.returnLoan("L002");

        assertEquals(0.0, member.outstandingFine());
        assertEquals(1, book.getAvailableCopies());
        assertEquals(LoanStatus.RETURNED, loan.status());
    }
}