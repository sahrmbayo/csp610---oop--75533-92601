package smartlib.domain;

public class StudentPolicy implements BorrowingPolicy {

    @Override
    public int maxBorrowLimit() {
        return 5;
    }

    @Override
    public int loanDurationDays() {
        return 21;
    }

    @Override
    public double dailyFineRate() {
        return 0.50;
    }
}