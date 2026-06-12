package smartlib.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LoanServiceTest {

    @Test
    void createLoanShouldReduceAvailableCopiesAndSaveLoan() {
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
                5,
                5
        );

        Loan loan = loanService.createLoan(member, book);

        assertNotNull(loan);
        assertEquals(LoanStatus.ACTIVE, loan.status());
        assertEquals(4, book.getAvailableCopies());
        assertTrue(loanRepository.findById(loan.loanID()).isPresent());
    }

    @Test
    void createLoanShouldFailWhenBookIsNotAvailable() {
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
                2,
                0
        );

        assertThrows(IllegalStateException.class, () -> {
            loanService.createLoan(member, book);
        });
    }
}