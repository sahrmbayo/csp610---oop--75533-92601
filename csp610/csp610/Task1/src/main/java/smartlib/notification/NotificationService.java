package smartlib.notification;

import smartlib.domain.Member;

public interface NotificationService {
    void sendNotification(Member member, String message);
}
