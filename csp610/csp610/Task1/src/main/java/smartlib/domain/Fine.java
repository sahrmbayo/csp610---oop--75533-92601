package smartlib.domain;

import java.time.LocalDate;
import java.util.UUID;

public class Fine {
    private final String fineID;
    private final Loan loan;
    private final double amount;
    private final String reason;
    private LocalDate paidDate;
    private boolean paid;

    public Fine(Loan loan, double amount, String reason) {
        this.fineID = UUID.randomUUID().toString();
        this.loan = loan;
        this.amount = amount;
        this.reason = reason;
        this.paid = false;
    }

    public String getFineID() { return fineID; }
    public Loan getLoan() { return loan; }
    public double getAmount() { return amount; }
    public String getReason() { return reason; }
    public LocalDate getPaidDate() { return paidDate; }
    public boolean isPaid() { return paid; }

    public void markPaid(LocalDate paidDate) {
        this.paid = true;
        this.paidDate = paidDate;
    }

    @Override
    public String toString() {
        return String.format("Fine[id=%s, amount=%.2f, paid=%b]", fineID, amount, paid);
    }
}