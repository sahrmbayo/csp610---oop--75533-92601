package smartlib.domain;

import java.time.LocalDate;
import java.util.Objects;

public class Loan {

    private final String loanID;
    private final Book book;
    private final Member member;
    private final LocalDate loanDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private LoanStatus status;

    private final String notes;
    private final int renewalCount;
    private final String referenceCode;

    public Loan(String loanID, Book book, Member member,
                LocalDate loanDate, LocalDate dueDate) {
        this(loanID, book, member, loanDate, dueDate, "", 0, null);
    }

    public Loan(String loanID, Book book, Member member,
                LocalDate loanDate, LocalDate dueDate,
                String notes, int renewalCount, String referenceCode) {

        if (renewalCount < 0) {
            throw new IllegalArgumentException("Renewal count cannot be negative");
        }

        this.loanID = Objects.requireNonNull(loanID);
        this.book = Objects.requireNonNull(book);
        this.member = Objects.requireNonNull(member);
        this.loanDate = Objects.requireNonNull(loanDate);
        this.dueDate = Objects.requireNonNull(dueDate);
        this.returnDate = null;
        this.status = LoanStatus.ACTIVE;

        this.notes = notes == null ? "" : notes;
        this.renewalCount = renewalCount;
        this.referenceCode = referenceCode;
    }

    public String loanID() {
        return loanID;
    }

    public Book book() {
        return book;
    }

    public Member member() {
        return member;
    }

    public LocalDate loanDate() {
        return loanDate;
    }

    public LocalDate dueDate() {
        return dueDate;
    }

    public LocalDate returnDate() {
        return returnDate;
    }

    public LoanStatus status() {
        return status;
    }

    public String notes() {
        return notes;
    }

    public int renewalCount() {
        return renewalCount;
    }

    public String referenceCode() {
        return referenceCode;
    }

    public boolean isOverdue(LocalDate today) {
        return status == LoanStatus.ACTIVE && today.isAfter(dueDate);
    }

    public void markReturned(LocalDate returnDate) {
        this.returnDate = Objects.requireNonNull(returnDate);
        this.status = LoanStatus.RETURNED;
    }

    public void markOverdue() {
        if (status == LoanStatus.ACTIVE) {
            this.status = LoanStatus.OVERDUE;
        }
    }
}