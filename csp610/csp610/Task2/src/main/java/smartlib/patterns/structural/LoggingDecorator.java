// task2/src/main/java/smartlib/patterns/structural/LoggingDecorator.java
package smartlib.patterns.structural;

import smartlib.domain.Notifiable;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class LoggingDecorator extends NotificationDecorator {

    private static final int PREVIEW_LEN = 60;

    private final List<String> logEntries =
            Collections.synchronizedList(new ArrayList<>());

    public LoggingDecorator(NotificationService wrapped) {
        super(wrapped);
    }

    @Override
    public void send(Notifiable recipient, String message) {
        String entry = String.format(
                "[LOG %s] to=%-30s msg='%s'",
                Instant.now(),
                recipient.getContactAddress(),
                preview(message));

        logEntries.add(entry);
        System.out.println(entry);

        wrapped.send(recipient, message);   // delegate
    }

    public List<String> getLogEntries() {
        synchronized (logEntries) {
            return Collections.unmodifiableList(new ArrayList<>(logEntries));
        }
    }

    public void clearLog() {
        logEntries.clear();
    }

    public int getLogCount() { return logEntries.size(); }

    // ── Helper ────────────────────────────────────────────────────────────

    private static String preview(String s) {
        if (s == null) return "(null)";
        return s.length() <= PREVIEW_LEN
                ? s
                : s.substring(0, PREVIEW_LEN) + "…";
    }
}
