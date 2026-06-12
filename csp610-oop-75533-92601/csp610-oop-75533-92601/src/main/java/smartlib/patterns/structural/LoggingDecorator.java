package smartlib.patterns.structural;

import smartlib.domain.Notifiable;

import java.time.LocalDateTime;

/**
 * Logs recipient, message, and timestamp before delegating.
 */
public class LoggingDecorator extends NotificationDecorator {

    public LoggingDecorator(NotificationService wrapped) {
        super(wrapped);
    }

    @Override
    public void send(Notifiable recipient, String message) {
        System.out.println("[LOG] Time: " + LocalDateTime.now());
        System.out.println("[LOG] Recipient: " + recipient.getContactAddress());
        System.out.println("[LOG] Message: " + message);

        super.send(recipient, message);
    }
}