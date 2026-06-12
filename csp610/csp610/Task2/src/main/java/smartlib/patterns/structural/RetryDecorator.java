// task2/src/main/java/smartlib/patterns/structural/RetryDecorator.java
package smartlib.patterns.structural;

import smartlib.domain.Notifiable;

/**
 * Decorator that adds retry capability with exponential backoff to a NotificationService.
 */
public class RetryDecorator extends NotificationDecorator {

    private final int  maxAttempts;
    private final long initialDelayMs;

    public RetryDecorator(NotificationService wrapped, int maxAttempts) {
        this(wrapped, maxAttempts, 100L);
    }
    public RetryDecorator(NotificationService wrapped,
                          int maxAttempts,
                          long initialDelayMs) {
        super(wrapped);
        if (maxAttempts < 1)
            throw new IllegalArgumentException(
                    "maxAttempts must be ≥ 1, got: " + maxAttempts);
        this.maxAttempts    = maxAttempts;
        this.initialDelayMs = initialDelayMs;
    }

    @Override
    public void send(Notifiable recipient, String message) {
        RuntimeException lastException = null;
        long delay = initialDelayMs;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                wrapped.send(recipient, message);
                return;                     // success — exit immediately
            } catch (RuntimeException ex) {
                lastException = ex;
                System.err.printf(
                        "[RETRY] Attempt %d/%d failed for %s → %s%n",
                        attempt, maxAttempts,
                        recipient.getContactAddress(),
                        ex.getMessage());

                if (attempt < maxAttempts) {
                    try {
                        Thread.sleep(delay);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                    delay *= 2; // exponential backoff
                }
            }
        }
        // If we get here, all attempts failed
        throw lastException;
    }
}