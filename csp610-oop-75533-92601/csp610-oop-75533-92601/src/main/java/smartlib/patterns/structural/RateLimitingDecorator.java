package smartlib.patterns.structural;

import smartlib.domain.Notifiable;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Allows at most maxPerMinute notifications per recipient per minute.
 * Excess notifications are dropped and logged.
 */
public class RateLimitingDecorator extends NotificationDecorator {

    private final int maxPerMinute;
    private final Map<String, List<Instant>> sentHistory = new ConcurrentHashMap<>();

    public RateLimitingDecorator(NotificationService wrapped, int maxPerMinute) {
        super(wrapped);

        if (maxPerMinute < 1) {
            throw new IllegalArgumentException("Max per minute must be at least 1");
        }

        this.maxPerMinute = maxPerMinute;
    }

    @Override
    public void send(Notifiable recipient, String message) {
        String recipientAddress = recipient.getContactAddress();
        Instant now = Instant.now();
        Instant oneMinuteAgo = now.minusSeconds(60);

        sentHistory.putIfAbsent(recipientAddress, new ArrayList<>());

        List<Instant> timestamps = sentHistory.get(recipientAddress);

        synchronized (timestamps) {
            timestamps.removeIf(time -> time.isBefore(oneMinuteAgo));

            if (timestamps.size() >= maxPerMinute) {
                System.out.println("[RATE LIMIT] Notification dropped for: " + recipientAddress);
                return;
            }

            timestamps.add(now);
        }

        super.send(recipient, message);
    }
}