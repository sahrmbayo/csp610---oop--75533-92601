package smartlib.patterns.behavioural;

import java.time.Instant;

/**
 * Typed event published on the library event bus.
 */
public record LibraryEvent(
        EventType type,
        Object payload,
        Instant occurredAt
) {
}