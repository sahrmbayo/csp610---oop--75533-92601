package smartlib.patterns.behavioural;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class LibraryEventBusTest {

    @Test
    void listenerShouldReceiveCorrectEventPayload() {
        LibraryEventBus eventBus = new LibraryEventBus();

        String payload = "Loan L001 returned";

        AtomicBoolean received = new AtomicBoolean(false);

        LibraryEventListener listener = event -> {
            assertEquals(EventType.BOOK_RETURNED, event.type());
            assertEquals(payload, event.payload());
            received.set(true);
        };

        eventBus.subscribe(listener);

        LibraryEvent event = new LibraryEvent(
                EventType.BOOK_RETURNED,
                payload,
                Instant.now()
        );

        eventBus.publish(event);

        assertTrue(received.get());
    }

    @Test
    void unsubscribeShouldPreventFurtherNotifications() {
        LibraryEventBus eventBus = new LibraryEventBus();

        AtomicInteger count = new AtomicInteger(0);

        LibraryEventListener listener = event -> count.incrementAndGet();

        eventBus.subscribe(listener);

        eventBus.publish(new LibraryEvent(
                EventType.BOOK_BORROWED,
                "First event",
                Instant.now()
        ));

        eventBus.unsubscribe(listener);

        eventBus.publish(new LibraryEvent(
                EventType.BOOK_RETURNED,
                "Second event",
                Instant.now()
        ));

        assertEquals(1, count.get());
    }

    @Test
    void exceptionInOneListenerShouldNotStopOtherListeners() {
        LibraryEventBus eventBus = new LibraryEventBus();

        AtomicBoolean secondListenerCalled = new AtomicBoolean(false);

        LibraryEventListener badListener = event -> {
            throw new RuntimeException("Listener failed");
        };

        LibraryEventListener goodListener = event -> {
            secondListenerCalled.set(true);
        };

        eventBus.subscribe(badListener);
        eventBus.subscribe(goodListener);

        LibraryEvent event = new LibraryEvent(
                EventType.FINE_IMPOSED,
                "Fine imposed",
                Instant.now()
        );

        assertDoesNotThrow(() -> eventBus.publish(event));

        assertTrue(secondListenerCalled.get());
    }

    @Test
    void auditLogListenerShouldStoreAllEvents() {
        LibraryEventBus eventBus = new LibraryEventBus();
        AuditLogListener auditLogListener = new AuditLogListener();

        eventBus.subscribe(auditLogListener);

        eventBus.publish(new LibraryEvent(
                EventType.MEMBER_REGISTERED,
                "Member M001 registered",
                Instant.now()
        ));

        eventBus.publish(new LibraryEvent(
                EventType.BOOK_BORROWED,
                "Book borrowed",
                Instant.now()
        ));

        assertEquals(2, auditLogListener.getAuditTrail().size());
    }
}