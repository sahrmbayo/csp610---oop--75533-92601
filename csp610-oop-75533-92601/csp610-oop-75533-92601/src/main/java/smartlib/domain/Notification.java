package smartlib.domain;

import java.time.LocalDateTime;
import java.util.Objects;

public class Notification {

    private final String notificationID;
    private final Member member;
    private final String message;
    private final LocalDateTime sentAt;
    private final NotificationChannel channel;

    public Notification(String notificationID, Member member, String message,
                        LocalDateTime sentAt, NotificationChannel channel) {

        this.notificationID = Objects.requireNonNull(notificationID);
        this.member = Objects.requireNonNull(member);
        this.message = Objects.requireNonNull(message);
        this.sentAt = Objects.requireNonNull(sentAt);
        this.channel = Objects.requireNonNull(channel);
    }

    public String notificationID() {
        return notificationID;
    }

    public Member member() {
        return member;
    }

    public String message() {
        return message;
    }

    public LocalDateTime sentAt() {
        return sentAt;
    }

    public NotificationChannel channel() {
        return channel;
    }
}