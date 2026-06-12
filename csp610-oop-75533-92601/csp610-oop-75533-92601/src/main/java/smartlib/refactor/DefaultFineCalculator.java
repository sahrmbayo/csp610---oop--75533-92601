package smartlib.refactor;

import smartlib.domain.BorrowingPolicy;
import smartlib.domain.BorrowingPolicyFactory;
import smartlib.domain.Loan;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Default implementation for calculating overdue fines.
 */
public class DefaultFineCalculator implements FineCalculator {

    @Override
    public double calculateFine(Loan loan) {
        LocalDate returnDate = loan.returnDate() != null
                ? loan.returnDate()
                : LocalDate.now();

        if (!returnDate.isAfter(loan.dueDate())) {
            return 0.0;
        }

        long overdueDays = ChronoUnit.DAYS.between(loan.dueDate(), returnDate);

        BorrowingPolicy policy =
                BorrowingPolicyFactory.getPolicy(loan.member().membershipType());

        return overdueDays * policy.dailyFineRate();
    }
}