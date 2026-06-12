package smartlib.patterns.structural;

import smartlib.domain.Notifiable;

import java.util.Objects;

/**
 * Abstract decorator that delegates notification sending to a wrapped service.
 */
public abstract class NotificationDecorator implements NotificationService {

    protected final NotificationService wrapped;

    protected NotificationDecorator(NotificationService wrapped) {
        this.wrapped = Objects.requireNonNull(wrapped, "Wrapped service cannot be null");
    }

    @Override
    public void send(Notifiable recipient, String message) {
        wrapped.send(recipient, message);
    }
}