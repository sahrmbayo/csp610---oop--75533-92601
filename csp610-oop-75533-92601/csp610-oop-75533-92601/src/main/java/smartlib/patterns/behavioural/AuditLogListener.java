package smartlib.patterns.behavioural;

import java.util.ArrayList;
import java.util.List;

/**
 * Logs all library events to an append-only audit trail.
 */
public class AuditLogListener implements LibraryEventListener {

    private final List<LibraryEvent> auditTrail = new ArrayList<>();

    @Override
    public void onEvent(LibraryEvent event) {
        auditTrail.add(event);

        System.out.println("[AUDIT] " + event.type()
                + " occurred at " + event.occurredAt());
    }

    public List<LibraryEvent> getAuditTrail() {
        return List.copyOf(auditTrail);
    }
}