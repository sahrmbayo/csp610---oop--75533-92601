package smartlib.domain;

public interface BorrowingPolicy {
    int maxBorrowLimit();
    int loanDurationDays();
    double dailyFineRate();
}
