package smartlib.refactor;

import org.junit.jupiter.api.Test;
import smartlib.domain.Book;
import smartlib.domain.Loan;
import smartlib.domain.LoanStatus;
import smartlib.domain.Member;
import smartlib.domain.MembershipType;
import smartlib.domain.NotificationChannel;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RefactoredLibraryManagerTest {

    @Test
    void returnBookShouldMarkLoanReturnedSaveLoanAndSendNotification() {
        LoanRecordRepository loanRepository = mock(LoanRecordRepository.class);
        FineCalculator fineCalculator = mock(FineCalculator.class);
        NotificationSender notificationSender = mock(NotificationSender.class);
        ReportGenerator reportGenerator = mock(ReportGenerator.class);

        RefactoredLibraryManager manager = new RefactoredLibraryManager(
                loanRepository,
                fineCalculator,
                notificationSender,
                reportGenerator
        );

        Member member = new Member(
                "M001",
                "Sahr Mbayo",
                "mbayo262@gmail.com",
                "075088079",
                MembershipType.STANDARD,
                LocalDate.now(),
                NotificationChannel.EMAIL
        );

        Book book = new Book(
                "ISBN001",
                "Object-Oriented Programming Techniques",
                "A. J. Fofanah",
                "Computer Science",
                2026,
                1,
                0
        );

        Loan loan = new Loan(
                "L001",
                book,
                member,
                LocalDate.now().minusDays(10),
                LocalDate.now().plusDays(4)
        );

        when(loanRepository.findById("L001")).thenReturn(Optional.of(loan));
        when(fineCalculator.calculateFine(loan)).thenReturn(0.0);

        Loan returnedLoan = manager.returnBook("L001");

        assertEquals(LoanStatus.RETURNED, returnedLoan.status());
        assertEquals(1, book.getAvailableCopies());
        assertEquals(0.0, member.outstandingFine());

        verify(loanRepository).findById("L001");
        verify(fineCalculator).calculateFine(loan);
        verify(loanRepository).save(loan);
        verify(notificationSender).send(eq(member), contains("returned successfully"));
    }

    @Test
    void returnBookShouldAddFineWhenFineIsGreaterThanZero() {
        LoanRecordRepository loanRepository = mock(LoanRecordRepository.class);
        FineCalculator fineCalculator = mock(FineCalculator.class);
        NotificationSender notificationSender = mock(NotificationSender.class);
        ReportGenerator reportGenerator = mock(ReportGenerator.class);

        RefactoredLibraryManager manager = new RefactoredLibraryManager(
                loanRepository,
                fineCalculator,
                notificationSender,
                reportGenerator
        );

        Member member = new Member(
                "M002",
                "Sahr Mbayo",
                "mbayo262@gmail.com",
                "075088079",
                MembershipType.STUDENT,
                LocalDate.now(),
                NotificationChannel.EMAIL
        );

        Book book = new Book(
                "ISBN002",
                "Modern Java in Action",
                "Raoul-Gabriel Urma",
                "Programming",
                2018,
                1,
                0
        );

        Loan loan = new Loan(
                "L002",
                book,
                member,
                LocalDate.now().minusDays(30),
                LocalDate.now().minusDays(5)
        );

        when(loanRepository.findById("L002")).thenReturn(Optional.of(loan));
        when(fineCalculator.calculateFine(loan)).thenReturn(2.50);

        Loan returnedLoan = manager.returnBook("L002");

        assertEquals(LoanStatus.RETURNED, returnedLoan.status());
        assertEquals(2.50, member.outstandingFine());
        assertEquals(1, book.getAvailableCopies());

        verify(loanRepository).save(loan);
        verify(notificationSender).send(eq(member), contains("Fine: $2.5"));
    }

    @Test
    void returnBookShouldThrowExceptionWhenLoanDoesNotExist() {
        LoanRecordRepository loanRepository = mock(LoanRecordRepository.class);
        FineCalculator fineCalculator = mock(FineCalculator.class);
        NotificationSender notificationSender = mock(NotificationSender.class);
        ReportGenerator reportGenerator = mock(ReportGenerator.class);

        RefactoredLibraryManager manager = new RefactoredLibraryManager(
                loanRepository,
                fineCalculator,
                notificationSender,
                reportGenerator
        );

        when(loanRepository.findById("UNKNOWN")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            manager.returnBook("UNKNOWN");
        });

        verify(loanRepository).findById("UNKNOWN");
        verifyNoInteractions(fineCalculator);
        verifyNoInteractions(notificationSender);
    }

    @Test
    void generateReportShouldDelegateToReportGenerator() {
        LoanRecordRepository loanRepository = mock(LoanRecordRepository.class);
        FineCalculator fineCalculator = mock(FineCalculator.class);
        NotificationSender notificationSender = mock(NotificationSender.class);
        ReportGenerator reportGenerator = mock(ReportGenerator.class);

        RefactoredLibraryManager manager = new RefactoredLibraryManager(
                loanRepository,
                fineCalculator,
                notificationSender,
                reportGenerator
        );

        when(reportGenerator.generate(List.of())).thenReturn("SMARTLIB REPORT");

        String report = manager.generateReport(List.of());

        assertEquals("SMARTLIB REPORT", report);
        verify(reportGenerator).generate(List.of());
    }
}