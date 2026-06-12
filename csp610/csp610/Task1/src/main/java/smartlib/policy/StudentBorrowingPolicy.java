package smartlib.policy;

import smartlib.domain.BorrowingPolicy;

public class StudentBorrowingPolicy implements BorrowingPolicy {
    @Override public int maxBorrowLimit() { return 5; }
    @Override public int loanDurationDays() { return 21; }
    @Override public double dailyFineRate() { return 0.50; }
}
