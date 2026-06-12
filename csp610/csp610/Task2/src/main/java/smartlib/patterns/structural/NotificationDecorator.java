package smartlib.patterns.structural;

import smartlib.domain.Notifiable;

import java.util.Objects;

public abstract class NotificationDecorator implements NotificationService {

    protected final NotificationService wrapped;

    protected NotificationDecorator(NotificationService wrapped) {
        this.wrapped = Objects.requireNonNull(wrapped,
                "Wrapped NotificationService must not be null");
    }
    @Override
    public void send(Notifiable recipient, String message) {
        wrapped.send(recipient, message);
    }
}
