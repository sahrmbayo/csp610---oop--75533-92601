package smartlib.domain;

public class PremiumPolicy implements BorrowingPolicy {

    @Override
    public int maxBorrowLimit() {
        return 10;
    }

    @Override
    public int loanDurationDays() {
        return 28;
    }

    @Override
    public double dailyFineRate() {
        return 0.50;
    }
}