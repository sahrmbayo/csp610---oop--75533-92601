package smartlib.refactor;

import smartlib.domain.Loan;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Refactored version of LibraryManager.
 * It coordinates book return operations but delegates fine calculation,
 * notification, persistence, and reporting to separate abstractions.
 */
public class RefactoredLibraryManager {

    private final LoanRecordRepository loanRepository;
    private final FineCalculator fineCalculator;
    private final NotificationSender notificationSender;
    private final ReportGenerator reportGenerator;

    public RefactoredLibraryManager(LoanRecordRepository loanRepository,
                                    FineCalculator fineCalculator,
                                    NotificationSender notificationSender,
                                    ReportGenerator reportGenerator) {
        this.loanRepository = Objects.requireNonNull(loanRepository);
        this.fineCalculator = Objects.requireNonNull(fineCalculator);
        this.notificationSender = Objects.requireNonNull(notificationSender);
        this.reportGenerator = Objects.requireNonNull(reportGenerator);
    }

    public Loan returnBook(String loanID) {
        Loan loan = loanRepository.findById(loanID)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found: " + loanID));

        loan.markReturned(LocalDate.now());

        double fine = fineCalculator.calculateFine(loan);

        if (fine > 0) {
            loan.member().addFine(fine);
        }

        loan.book().returnCopy();

        loanRepository.save(loan);

        String message = "Your book '" + loan.book().title()
                + "' has been returned successfully. Fine: $"
                + fine;

        notificationSender.send(loan.member(), message);

        return loan;
    }

    public String generateReport(List<Loan> loans) {
        return reportGenerator.generate(loans);
    }
}