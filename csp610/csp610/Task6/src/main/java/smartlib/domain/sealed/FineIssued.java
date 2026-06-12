package smartlib.domain.sealed;

import smartlib.domain.records.FineRecord;
import smartlib.domain.records.MemberRecord;

import java.time.LocalDateTime;
import java.util.Objects;

public record FineIssued(
        String eventId,
        LocalDateTime timestamp,
        String actorId,
        MemberRecord member,
        FineRecord fine
) implements LibraryEvent {

    public FineIssued {
        Objects.requireNonNull(eventId, "Event ID must not be null");
        Objects.requireNonNull(timestamp, "Timestamp must not be null");
        Objects.requireNonNull(actorId, "Actor ID must not be null");
        Objects.requireNonNull(member, "Member must not be null");
        Objects.requireNonNull(fine, "Fine must not be null");
    }

    @Override
    public String description() {
        return "Fine of $%.2f issued to member [%s]. Reason: %s"
                .formatted(fine.amount(), member.name(), fine.reason());
    }
}
