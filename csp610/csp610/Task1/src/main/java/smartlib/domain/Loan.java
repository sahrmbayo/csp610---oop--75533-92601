package smartlib.domain;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public class Loan {
    private final String loanID;
    private final Book book;
    private final Member member;
    private final LocalDate loanDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private LoanStatus status;

    public Loan(Book book, Member member, LocalDate loanDate, LocalDate dueDate) {
        this.loanID = UUID.randomUUID().toString();
        this.book = Objects.requireNonNull(book);
        this.member = Objects.requireNonNull(member);
        this.loanDate = Objects.requireNonNull(loanDate);
        this.dueDate = Objects.requireNonNull(dueDate);
        this.status = LoanStatus.ACTIVE;
    }

    // Constructor with explicit ID (for repository retrieval)
    public Loan(String loanID, Book book, Member member,
                LocalDate loanDate, LocalDate dueDate) {
        this.loanID = loanID;
        this.book = book;
        this.member = member;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.status = LoanStatus.ACTIVE;
    }

    public String getLoanID() { return loanID; }
    public Book getBook() { return book; }
    public Member getMember() { return member; }
    public LocalDate getLoanDate() { return loanDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public LoanStatus getStatus() { return status; }

    public void markReturned(LocalDate returnDate) {
        this.returnDate = returnDate;
        this.status = LoanStatus.RETURNED;
    }

    public boolean isOverdue() {
        LocalDate checkDate = returnDate != null ? returnDate : LocalDate.now();
        return checkDate.isAfter(dueDate);
    }

    public long getDaysOverdue() {
        LocalDate checkDate = returnDate != null ? returnDate : LocalDate.now();
        if (checkDate.isAfter(dueDate)) {
            return java.time.temporal.ChronoUnit.DAYS.between(dueDate, checkDate);
        }
        return 0L;
    }

    @Override
    public String toString() {
        return String.format("Loan[id=%s, book=%s, member=%s, due=%s, status=%s]",
                loanID, book.getTitle(), member.getName(), dueDate, status);
    }
}
