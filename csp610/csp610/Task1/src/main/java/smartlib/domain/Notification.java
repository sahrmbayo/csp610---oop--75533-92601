package smartlib.domain;

import java.time.LocalDateTime;
import java.util.UUID;

public class Notification {
    private final String notificationID;
    private final Member member;
    private final String message;
    private final LocalDateTime sentAt;
    private final NotificationChannel channel;

    public Notification(Member member, String message, NotificationChannel channel) {
        this.notificationID = UUID.randomUUID().toString();
        this.member = member;
        this.message = message;
        this.sentAt = LocalDateTime.now();
        this.channel = channel;
    }

    public String getNotificationID() { return notificationID; }
    public Member getMember() { return member; }
    public String getMessage() { return message; }
    public LocalDateTime getSentAt() { return sentAt; }
    public NotificationChannel getChannel() { return channel; }
}
