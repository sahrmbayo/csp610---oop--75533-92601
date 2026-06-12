package smartlib.domain.sealed;

import java.time.LocalDateTime;

public sealed interface LibraryEvent
        permits BookBorrowed, BookReturned, BookReserved,
        ReservationExpired, FineIssued, FinePaid {

    String eventId();
    LocalDateTime timestamp();
    String actorId();
    String description();
}
