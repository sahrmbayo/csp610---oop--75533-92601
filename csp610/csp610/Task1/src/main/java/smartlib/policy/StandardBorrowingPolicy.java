package smartlib.policy;

import smartlib.domain.BorrowingPolicy;

public class StandardBorrowingPolicy implements BorrowingPolicy {
    @Override public int maxBorrowLimit() { return 3; }
    @Override public int loanDurationDays() { return 14; }
    @Override public double dailyFineRate() { return 0.50; }
}
