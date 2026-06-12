package smartlib.refactor;

import smartlib.domain.Member;

/**
 * Sends notification using email.
 */
public class EmailNotificationSender implements NotificationSender {

    @Override
    public void send(Member member, String message) {
        System.out.println("Email sent to " + member.email());
        System.out.println("Message: " + message);
    }
}