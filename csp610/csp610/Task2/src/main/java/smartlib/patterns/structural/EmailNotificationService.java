package smartlib.patterns.structural;

import smartlib.domain.Notifiable;

public class EmailNotificationService implements NotificationService {

    @Override
    public void send(Notifiable recipient, String message) {
        System.out.printf("[EMAIL] → %s%n  Message: %s%n",
                recipient.getContactAddress(), message);
    }
}
