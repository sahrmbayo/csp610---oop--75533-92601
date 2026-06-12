package smartlib.domain;

public enum MembershipType {
    STANDARD(3, 14, 0.50),
    PREMIUM(10, 28, 0.50),
    STUDENT(5, 21, 0.50);

    private final int maxBorrowLimit;
    private final int loanDurationDays;
    private final double dailyFineRate;

    MembershipType(int maxBorrowLimit, int loanDurationDays, double dailyFineRate) {
        this.maxBorrowLimit = maxBorrowLimit;
        this.loanDurationDays = loanDurationDays;
        this.dailyFineRate = dailyFineRate;
    }

    public int getMaxBorrowLimit() { return maxBorrowLimit; }
    public int getLoanDurationDays() { return loanDurationDays; }
    public double getDailyFineRate() { return dailyFineRate; }
}
