package smartlib.domain.records;

import smartlib.domain.LoanStatus;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

public record LoanRecord(
        String loanId,
        BookRecord book,
        MemberRecord member,
        LocalDate loanDate,
        LocalDate dueDate,
        LocalDate returnDate,
        LoanStatus status
) {
    public LoanRecord {
        Objects.requireNonNull(loanId, "Loan ID must not be null");
        Objects.requireNonNull(book, "Book must not be null");
        Objects.requireNonNull(member, "Member must not be null");
        Objects.requireNonNull(loanDate, "Loan date must not be null");
        Objects.requireNonNull(dueDate, "Due date must not be null");
        Objects.requireNonNull(status, "Status must not be null");
        if (dueDate.isBefore(loanDate))
            throw new IllegalArgumentException("Due date cannot be before loan date");
    }

    public static LoanRecord create(String loanId, BookRecord book, MemberRecord member, LocalDate loanDate) {
        LocalDate dueDate = loanDate.plusDays(member.loanDurationDays());
        return new LoanRecord(loanId, book, member, loanDate, dueDate, null, LoanStatus.ACTIVE);
    }

    public Optional<LocalDate> getReturnDate() {
        return Optional.ofNullable(returnDate);
    }

    public boolean isOverdue() {
        LocalDate effectiveDate = returnDate != null ? returnDate : LocalDate.now();
        return effectiveDate.isAfter(dueDate);
    }

    public long overdueDays() {
        if (!isOverdue()) return 0;
        LocalDate effectiveDate = returnDate != null ? returnDate : LocalDate.now();
        return dueDate.until(effectiveDate).getDays();
    }

    public LoanRecord withReturn(LocalDate date) {
        LoanStatus newStatus = date.isAfter(dueDate) ? LoanStatus.OVERDUE : LoanStatus.RETURNED;
        return new LoanRecord(loanId, book, member, loanDate, dueDate, date, newStatus);
    }
}
