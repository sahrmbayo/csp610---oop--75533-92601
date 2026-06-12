package smartlib.concurrency;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

public class LibraryStatistics {

    private final LongAdder totalLoansIssued;
    private final LongAdder totalReturnsProcessed;
    private final LongAdder totalFinesIssued;
    private final LongAdder totalOverdueReturns;
    private final AtomicLong totalFineAmountCents;

    public LibraryStatistics() {
        this.totalLoansIssued = new LongAdder();
        this.totalReturnsProcessed = new LongAdder();
        this.totalFinesIssued = new LongAdder();
        this.totalOverdueReturns = new LongAdder();
        this.totalFineAmountCents = new AtomicLong(0);
    }

    public void recordLoanIssued() {
        totalLoansIssued.increment();
    }

    public void recordReturnProcessed() {
        totalReturnsProcessed.increment();
    }

    public void recordFineIssued(double amount) {
        totalFinesIssued.increment();
        long cents = Math.round(amount * 100);
        totalFineAmountCents.addAndGet(cents);
    }

    public void recordOverdueReturn() {
        totalOverdueReturns.increment();
    }

    public long getTotalLoansIssued() { return totalLoansIssued.sum(); }
    public long getTotalReturnsProcessed() { return totalReturnsProcessed.sum(); }
    public long getTotalFinesIssued() { return totalFinesIssued.sum(); }
    public long getTotalOverdueReturns() { return totalOverdueReturns.sum(); }

    public double getTotalFineAmount() {
        return totalFineAmountCents.get() / 100.0;
    }

    public void reset() {
        totalLoansIssued.reset();
        totalReturnsProcessed.reset();
        totalFinesIssued.reset();
        totalOverdueReturns.reset();
        totalFineAmountCents.set(0);
    }

    @Override
    public String toString() {
        return "LibraryStatistics{" +
                "loansIssued=" + getTotalLoansIssued() +
                ", returnsProcessed=" + getTotalReturnsProcessed() +
                ", finesIssued=" + getTotalFinesIssued() +
                ", overdueReturns=" + getTotalOverdueReturns() +
                ", totalFineAmount=$" + String.format("%.2f", getTotalFineAmount()) +
                "}";
    }
}
