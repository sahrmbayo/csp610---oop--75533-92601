package smartlib.service;

import smartlib.domain.BorrowingPolicy;
import smartlib.domain.Loan;

public class FineCalculator {
    private final BorrowingPolicy policy;

    public FineCalculator(BorrowingPolicy policy) {
        this.policy = policy;
    }

    public double calculate(Loan loan) {
        long daysOverdue = loan.getDaysOverdue();
        return daysOverdue > 0 ? daysOverdue * policy.dailyFineRate() : 0.0;
    }
}

