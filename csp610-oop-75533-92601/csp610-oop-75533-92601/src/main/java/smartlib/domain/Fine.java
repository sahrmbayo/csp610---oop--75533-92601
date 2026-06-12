package smartlib.domain;

import java.time.LocalDate;
import java.util.Objects;

public class Fine {

    private final String fineID;
    private final Loan loan;
    private final double amount;
    private final String reason;
    private LocalDate paidDate;

    public Fine(String fineID, Loan loan, double amount, String reason) {
        if (amount < 0) {
            throw new IllegalArgumentException("Fine amount cannot be negative");
        }

        this.fineID = Objects.requireNonNull(fineID);
        this.loan = Objects.requireNonNull(loan);
        this.amount = amount;
        this.reason = Objects.requireNonNull(reason);
        this.paidDate = null;
    }

    public String fineID() {
        return fineID;
    }

    public Loan loan() {
        return loan;
    }

    public double amount() {
        return amount;
    }

    public String reason() {
        return reason;
    }

    public LocalDate paidDate() {
        return paidDate;
    }

    public boolean isPaid() {
        return paidDate != null;
    }

    public void markPaid(LocalDate paidDate) {
        this.paidDate = Objects.requireNonNull(paidDate);
    }
}