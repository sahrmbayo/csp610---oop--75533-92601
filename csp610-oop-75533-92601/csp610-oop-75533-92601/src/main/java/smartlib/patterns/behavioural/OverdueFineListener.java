package smartlib.patterns.behavioural;

import smartlib.domain.BorrowingPolicy;
import smartlib.domain.BorrowingPolicyFactory;
import smartlib.domain.Loan;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Listens for BOOK_RETURNED events and imposes a fine if the loan is overdue.
 */
public class OverdueFineListener implements LibraryEventListener {

    @Override
    public void onEvent(LibraryEvent event) {
        if (event.type() != EventType.BOOK_RETURNED) {
            return;
        }

        if (!(event.payload() instanceof Loan loan)) {
            return;
        }

        LocalDate returnDate = loan.returnDate() != null
                ? loan.returnDate()
                : LocalDate.now();

        if (!returnDate.isAfter(loan.dueDate())) {
            return;
        }

        long overdueDays = ChronoUnit.DAYS.between(loan.dueDate(), returnDate);

        BorrowingPolicy policy =
                BorrowingPolicyFactory.getPolicy(loan.member().membershipType());

        double fineAmount = overdueDays * policy.dailyFineRate();

        loan.member().addFine(fineAmount);

        System.out.println("[FINE] Fine imposed: $" + fineAmount
                + " for " + overdueDays + " overdue day(s).");
    }
}