package smartlib.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BorrowingLimitTest {

    @Test
    void standardMemberCannotBorrowMoreThanThreeBooks() {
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

        Book book1 = new Book("ISBN001", "Book One", "Author A", "CS", 2020, 1, 1);
        Book book2 = new Book("ISBN002", "Book Two", "Author B", "CS", 2021, 1, 1);
        Book book3 = new Book("ISBN003", "Book Three", "Author C", "CS", 2022, 1, 1);
        Book book4 = new Book("ISBN004", "Book Four", "Author D", "CS", 2023, 1, 1);

        loanService.createLoan(member, book1);
        loanService.createLoan(member, book2);
        loanService.createLoan(member, book3);

        assertFalse(loanService.canBorrow(member));

        assertThrows(IllegalStateException.class, () -> {
            loanService.createLoan(member, book4);
        });
    }

    @Test
    void studentMemberCanBorrowUpToFiveBooks() {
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

        for (int i = 1; i <= 5; i++) {
            Book book = new Book(
                    "ISBN-STU-" + i,
                    "Student Book " + i,
                    "Author " + i,
                    "Education",
                    2020 + i,
                    1,
                    1
            );

            loanService.createLoan(member, book);
        }

        assertFalse(loanService.canBorrow(member));
    }

    @Test
    void premiumMemberCanBorrowUpToTenBooks() {
        Repository<Loan, String> loanRepository =
                new InMemoryRepository<>(Loan::loanID);

        LoanService loanService = new DefaultLoanService(loanRepository);

        Member member = new Member(
                "M003",
                "Mohamed Conteh",
                "mohamed@example.com",
                "088000000",
                MembershipType.PREMIUM,
                LocalDate.now(),
                NotificationChannel.EMAIL
        );

        for (int i = 1; i <= 10; i++) {
            Book book = new Book(
                    "ISBN-PRE-" + i,
                    "Premium Book " + i,
                    "Author " + i,
                    "Research",
                    2010 + i,
                    1,
                    1
            );

            loanService.createLoan(member, book);
        }

        assertFalse(loanService.canBorrow(member));
    }
}