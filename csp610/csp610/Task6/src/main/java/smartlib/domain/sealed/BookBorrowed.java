package smartlib.domain.sealed;

import smartlib.domain.records.BookRecord;
import smartlib.domain.records.LoanRecord;
import smartlib.domain.records.MemberRecord;

import java.time.LocalDateTime;
import java.util.Objects;

public record BookBorrowed(
        String eventId,
        LocalDateTime timestamp,
        String actorId,
        MemberRecord member,
        BookRecord book,
        LoanRecord loan
) implements LibraryEvent {

    public BookBorrowed {
        Objects.requireNonNull(eventId, "Event ID must not be null");
        Objects.requireNonNull(timestamp, "Timestamp must not be null");
        Objects.requireNonNull(actorId, "Actor ID must not be null");
        Objects.requireNonNull(member, "Member must not be null");
        Objects.requireNonNull(book, "Book must not be null");
        Objects.requireNonNull(loan, "Loan must not be null");
    }

    @Override
    public String description() {
        return "Member [%s] borrowed book [%s] (Loan ID: %s, Due: %s)"
                .formatted(member.name(), book.title(), loan.loanId(), loan.dueDate());
    }
}
