package smartlib.patterns.structural;

import smartlib.domain.Notifiable;

public interface NotificationService {

    void send(Notifiable recipient, String message);
}
