package smartlib.patterns.structural;

import smartlib.domain.Notifiable;

/**
 * Base notification contract.
 */
public interface NotificationService {
    void send(Notifiable recipient, String message);
}