package smartlib.domain;

/**
 * Anything that can receive notifications.
 */
public interface Notifiable {
    String getContactAddress();

    NotificationChannel preferredChannel();
}