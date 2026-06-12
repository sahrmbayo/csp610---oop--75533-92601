package smartlib.domain.sealed;

import smartlib.domain.records.BookRecord;
import smartlib.domain.records.MemberRecord;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public record BookReserved(
        String eventId,
        LocalDateTime timestamp,
        String actorId,
        MemberRecord member,
        BookRecord book,
        String reservationId,
        LocalDate expiryDate
) implements LibraryEvent {

    public BookReserved {
        Objects.requireNonNull(eventId, "Event ID must not be null");
        Objects.requireNonNull(timestamp, "Timestamp must not be null");
        Objects.requireNonNull(actorId, "Actor ID must not be null");
        Objects.requireNonNull(member, "Member must not be null");
        Objects.requireNonNull(book, "Book must not be null");
        Objects.requireNonNull(reservationId, "Reservation ID must not be null");
        Objects.requireNonNull(expiryDate, "Expiry date must not be null");
    }

    @Override
    public String description() {
        return "Member [%s] reserved book [%s] (Reservation: %s, Expires: %s)"
                .formatted(member.name(), book.title(), reservationId, expiryDate);
    }
}
