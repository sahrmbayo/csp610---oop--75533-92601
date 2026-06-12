package smartlib.domain;

/**
 * Borrowing policy varies by membership type.
 */
public interface BorrowingPolicy {
    int maxBorrowLimit();

    int loanDurationDays();

    double dailyFineRate();
}