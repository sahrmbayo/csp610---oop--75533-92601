package smartlib.patterns.structural;

import smartlib.domain.Notifiable;

/**
 * Concrete notification service that sends messages through email.
 */
public class EmailNotificationService implements NotificationService {

    @Override
    public void send(Notifiable recipient, String message) {
        System.out.println("Sending email to " + recipient.getContactAddress());
        System.out.println("Message: " + message);
    }
}