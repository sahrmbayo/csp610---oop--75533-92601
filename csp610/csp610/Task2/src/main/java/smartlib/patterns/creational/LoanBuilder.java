package smartlib.patterns.creational;


import smartlib.domain.BorrowingPolicy;
import smartlib.domain.Loan;
import smartlib.domain.Member;
import smartlib.policy.BorrowingPolicyFactory;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public final class LoanBuilder {

    // ── Mandatory ──────────────────────────────────────────────────────────
    private final Member member;
    private final Book   book;

    // ── Optional with defaults ─────────────────────────────────────────────
    private String    notes         = "";
    private int       renewalCount  = 0;
    private String    referenceCode = null;
    private LocalDate loanDate      = LocalDate.now();

    public LoanBuilder(Member member, Book book) {
        this.member = Objects.requireNonNull(member, "Member must not be null");
        this.book   = Objects.requireNonNull(book,   "Book must not be null");
    }

    public LoanBuilder notes(String notes) {
        this.notes = (notes == null) ? "" : notes;
        return this;
    }

    public LoanBuilder renewalCount(int count) {
        if (count < 0)
            throw new IllegalArgumentException(
                    "Renewal count cannot be negative: " + count);
        this.renewalCount = count;
        return this;
    }
    public LoanBuilder referenceCode(String code) {
        this.referenceCode = code;
        return this;
    }

    public LoanBuilder loanDate(LocalDate date) {
        this.loanDate = Objects.requireNonNull(date, "Loan date must not be null");
        return this;
    }

    public Loan build() {
        // ── Validate ───────────────────────────────────────────────────────
        if (!book.isAvailable()) {
            throw new IllegalStateException(
                    "Cannot create loan: no available copies of '"
                            + book.getTitle() + "'");
        }

        // ── Derive due-date from membership-type policy ────────────────────
        BorrowingPolicy policy =
                BorrowingPolicyFactory.forMembershipType(member.getMembershipType());
        LocalDate dueDate = loanDate.plusDays(policy.loanDurationDays());

        // ── Construct Loan ─────────────────────────────────────────────────
        Loan loan = new Loan(
                UUID.randomUUID().toString(),
                book,
                member,
                loanDate,
                dueDate
        );
        LoanMetadata.attach(loan.getLoanID(), notes, renewalCount, referenceCode);
        return loan;
    }
}
