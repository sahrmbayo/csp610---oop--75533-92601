package smartlib.patterns.behavioural;

import smartlib.domain.Fine;
import smartlib.domain.Member;
import smartlib.domain.Reservation;
import smartlib.patterns.structural.NotificationService;

/**
 * Listens for important member-related events and sends notifications.
 */
public class MemberNotificationListener implements LibraryEventListener {

    private final NotificationService notificationService;

    public MemberNotificationListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Override
    public void onEvent(LibraryEvent event) {
        if (event.type() == EventType.RESERVATION_EXPIRED) {
            handleReservationExpired(event.payload());
        }

        if (event.type() == EventType.FINE_IMPOSED) {
            handleFineImposed(event.payload());
        }
    }

    private void handleReservationExpired(Object payload) {
        if (!(payload instanceof Reservation reservation)) {
            return;
        }

        Member member = reservation.member();

        String message = "Your reservation for '" +
                reservation.book().title() +
                "' has expired.";

        notificationService.send(member, message);
    }

    private void handleFineImposed(Object payload) {
        if (!(payload instanceof Fine fine)) {
            return;
        }

        Member member = fine.loan().member();

        String message = "A fine of $" +
                fine.amount() +
                " has been imposed for: " +
                fine.reason();

        notificationService.send(member, message);
    }
}