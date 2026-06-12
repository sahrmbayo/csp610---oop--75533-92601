package smartlib.domain.sealed;

import smartlib.domain.records.FineRecord;
import smartlib.domain.records.MemberRecord;

import java.time.LocalDateTime;
import java.util.Objects;

public record FinePaid(
        String eventId,
        LocalDateTime timestamp,
        String actorId,
        MemberRecord member,
        FineRecord fine
) implements LibraryEvent {

    public FinePaid {
        Objects.requireNonNull(eventId, "Event ID must not be null");
        Objects.requireNonNull(timestamp, "Timestamp must not be null");
        Objects.requireNonNull(actorId, "Actor ID must not be null");
        Objects.requireNonNull(member, "Member must not be null");
        Objects.requireNonNull(fine, "Fine must not be null");
        if (!fine.isPaid()) throw new IllegalArgumentException("Fine must be marked as paid before emitting FinePaid event");
    }

    @Override
    public String description() {
        return "Member [%s] paid fine of $%.2f on %s."
                .formatted(member.name(), fine.amount(), fine.getPaidDate().orElse(null));
    }
}
