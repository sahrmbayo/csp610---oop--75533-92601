package smartlib.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class MemberBorrowingTest {

    @Test
    void memberWithFineGreaterThanTenCannotBorrow() {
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

        member.addFine(11.00);

        assertFalse(loanService.canBorrow(member));
    }

    @Test
    void memberWithFineTenOrLessCanBorrow() {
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

        member.addFine(10.00);

        assertTrue(loanService.canBorrow(member));
    }
}