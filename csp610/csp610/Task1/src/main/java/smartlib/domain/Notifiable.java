package smartlib.domain;

public interface Notifiable {
    String getContactAddress();
    NotificationChannel preferredChannel();
}