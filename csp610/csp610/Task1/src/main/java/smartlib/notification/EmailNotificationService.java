package smartlib.notification;

import smartlib.domain.Member;

import java.util.Properties;

/**
 * Service responsible for sending email notifications.
 * Follows Single Responsibility Principle - only handles email notifications.
 */
public class EmailNotificationService implements NotificationService {
    
    @Override
    public void sendNotification(Member member, String message) {
        // Email logic extracted from the original monolithic method
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        // ... JavaMail boilerplate ...
        System.out.println("Email sent to member: " + member.getContactAddress());
    }
}
