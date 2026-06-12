package smartlib.patterns.creational;

import smartlib.domain.Book;
import smartlib.domain.BorrowingPolicy;
import smartlib.domain.BorrowingPolicyFactory;
import smartlib.domain.Loan;
import smartlib.domain.Member;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Fluent builder for constructing complex Loan objects.
 * Mandatory fields: member, book.
 * Optional fields: notes, renewalCount, referenceCode.
 */
public final class LoanBuilder {

    private final Member member;
    private final Book book;

    private String notes = "";
    private int renewalCount = 0;
    private String referenceCode = null;

    public LoanBuilder(Member member, Book book) {
        this.member = Objects.requireNonNull(member, "Member cannot be null");
        this.book = Objects.requireNonNull(book, "Book cannot be null");
    }

    public LoanBuilder notes(String notes) {
        this.notes = notes;
        return this;
    }

    public LoanBuilder renewalCount(int count) {
        if (count < 0) {
            throw new IllegalArgumentException("Renewal count cannot be negative");
        }

        this.renewalCount = count;
        return this;
    }

    public LoanBuilder referenceCode(String code) {
        this.referenceCode = code;
        return this;
    }

    public Loan build() {
        if (!book.isAvailable()) {
            throw new IllegalStateException("Book is not available");
        }

        BorrowingPolicy policy = BorrowingPolicyFactory.getPolicy(member.membershipType());

        LocalDate loanDate = LocalDate.now();
        LocalDate dueDate = loanDate.plusDays(policy.loanDurationDays());

        return new Loan(
                UUID.randomUUID().toString(),
                book,
                member,
                loanDate,
                dueDate,
                notes,
                renewalCount,
                referenceCode
        );
    }
}