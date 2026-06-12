package smartlib.patterns.structural;

import smartlib.domain.Notifiable;

/**
 * Retries sending a notification if the wrapped service fails.
 */
public class RetryDecorator extends NotificationDecorator {

    private final int maxAttempts;

    public RetryDecorator(NotificationService wrapped, int maxAttempts) {
        super(wrapped);

        if (maxAttempts < 1) {
            throw new IllegalArgumentException("Max attempts must be at least 1");
        }

        this.maxAttempts = maxAttempts;
    }

    @Override
    public void send(Notifiable recipient, String message) {
        int attempt = 1;

        while (true) {
            try {
                wrapped.send(recipient, message);
                return;
            } catch (RuntimeException ex) {
                if (attempt >= maxAttempts) {
                    throw ex;
                }

                System.out.println("[RETRY] Attempt " + attempt + " failed. Retrying...");

                try {
                    long backoffTime = 100L * attempt;
                    Thread.sleep(backoffTime);
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Retry interrupted", interruptedException);
                }

                attempt++;
            }
        }
    }
}