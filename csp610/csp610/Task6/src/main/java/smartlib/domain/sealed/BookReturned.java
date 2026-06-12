package smartlib.domain.sealed;

import smartlib.domain.records.BookRecord;
import smartlib.domain.records.LoanRecord;
import smartlib.domain.records.MemberRecord;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

public record BookReturned(
        String eventId,
        LocalDateTime timestamp,
        String actorId,
        MemberRecord member,
        BookRecord book,
        LoanRecord loan,
        double fineAmount
) implements LibraryEvent {

    public BookReturned {
        Objects.requireNonNull(eventId, "Event ID must not be null");
        Objects.requireNonNull(timestamp, "Timestamp must not be null");
        Objects.requireNonNull(actorId, "Actor ID must not be null");
        Objects.requireNonNull(member, "Member must not be null");
        Objects.requireNonNull(book, "Book must not be null");
        Objects.requireNonNull(loan, "Loan must not be null");
        if (fineAmount < 0) throw new IllegalArgumentException("Fine amount must not be negative");
    }

    public boolean hadFine() {
        return fineAmount > 0;
    }

    public Optional<Double> getFineIfAny() {
        return hadFine() ? Optional.of(fineAmount) : Optional.empty();
    }

    @Override
    public String description() {
        String fineInfo = hadFine() ? " Fine: $%.2f".formatted(fineAmount) : " No fine.";
        return "Member [%s] returned book [%s].%s".formatted(member.name(), book.title(), fineInfo);
    }
}
