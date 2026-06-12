package smartlib.notification;

import smartlib.domain.Member;

public class SmsNotificationService implements NotificationService {
    @Override
    public void sendNotification(Member member, String message) {
        System.out.printf("[SMS] To: %s | Message: %s%n",
                member.getPhone(), message);
    }
}
