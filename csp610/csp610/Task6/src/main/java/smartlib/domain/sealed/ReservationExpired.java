package smartlib.domain.sealed;

import smartlib.domain.records.BookRecord;
import smartlib.domain.records.MemberRecord;

import java.time.LocalDateTime;
import java.util.Objects;

public record ReservationExpired(
        String eventId,
        LocalDateTime timestamp,
        String actorId,
        MemberRecord member,
        BookRecord book,
        String reservationId
) implements LibraryEvent {

    public ReservationExpired {
        Objects.requireNonNull(eventId, "Event ID must not be null");
        Objects.requireNonNull(timestamp, "Timestamp must not be null");
        Objects.requireNonNull(actorId, "Actor ID must not be null");
        Objects.requireNonNull(member, "Member must not be null");
        Objects.requireNonNull(book, "Book must not be null");
        Objects.requireNonNull(reservationId, "Reservation ID must not be null");
    }

    @Override
    public String description() {
        return "Reservation [%s] for book [%s] by member [%s] has expired."
                .formatted(reservationId, book.title(), member.name());
    }
}
