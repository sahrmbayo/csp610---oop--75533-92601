package smartlib.domain.records;

import smartlib.domain.NotificationChannel;

import java.time.LocalDateTime;
import java.util.Objects;

public record NotificationRecord(
        String notificationId,
        MemberRecord member,
        String message,
        LocalDateTime sentAt,
        NotificationChannel channel
) {
    public NotificationRecord {
        Objects.requireNonNull(notificationId, "Notification ID must not be null");
        Objects.requireNonNull(member, "Member must not be null");
        Objects.requireNonNull(message, "Message must not be null");
        Objects.requireNonNull(sentAt, "SentAt must not be null");
        Objects.requireNonNull(channel, "Channel must not be null");
        if (message.isBlank()) throw new IllegalArgumentException("Message must not be blank");
    }

    public static NotificationRecord now(String id, MemberRecord member, String message) {
        return new NotificationRecord(id, member, message, LocalDateTime.now(), member.preferredChannel());
    }
}
