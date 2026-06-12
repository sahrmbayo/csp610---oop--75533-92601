package smartlib.domain.records;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

public record FineRecord(
        String fineId,
        LoanRecord loan,
        double amount,
        String reason,
        LocalDate paidDate
) {
    public FineRecord {
        Objects.requireNonNull(fineId, "Fine ID must not be null");
        Objects.requireNonNull(loan, "Loan must not be null");
        Objects.requireNonNull(reason, "Reason must not be null");
        if (amount < 0) throw new IllegalArgumentException("Fine amount must not be negative");
    }

    public static FineRecord forOverdueLoan(String fineId, LoanRecord loan) {
        long overdueDays = loan.overdueDays();
        double amount = overdueDays * loan.member().membershipType().getDailyFineRate();
        String reason = "Overdue return: " + overdueDays + " day(s) late";
        return new FineRecord(fineId, loan, amount, reason, null);
    }

    public boolean isPaid() {
        return paidDate != null;
    }

    public Optional<LocalDate> getPaidDate() {
        return Optional.ofNullable(paidDate);
    }

    public FineRecord markPaid(LocalDate date) {
        Objects.requireNonNull(date, "Payment date must not be null");
        return new FineRecord(fineId, loan, amount, reason, date);
    }
}
