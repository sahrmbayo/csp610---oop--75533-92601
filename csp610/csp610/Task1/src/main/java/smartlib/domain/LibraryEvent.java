package smartlib.domain;

import java.time.LocalDateTime;

public class LibraryEvent {
    private final String eventType;
    private final LocalDateTime timestamp;
    private final String actor;
    private final String description;

    public LibraryEvent(String eventType, String actor, String description) {
        this.eventType = eventType;
        this.timestamp = LocalDateTime.now();
        this.actor = actor;
        this.description = description;
    }

    public String getEventType() { return eventType; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getActor() { return actor; }
    public String getDescription() { return description; }

    @Override
    public String toString() {
        return String.format("[%s] %s by %s: %s", eventType, timestamp, actor, description);
    }
}
