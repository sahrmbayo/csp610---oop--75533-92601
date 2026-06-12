package smartlib.modern;

import smartlib.patterns.behavioural.EventType;
import smartlib.patterns.behavioural.LibraryEvent;
import smartlib.patterns.behavioural.LibraryEventBus;
import smartlib.patterns.structural.NotificationService;

import java.time.Instant;

/**
 * Handles the different possible outcomes of a loan operation.
 */
public class LoanResultHandler {

    private final LibraryEventBus eventBus;
    private final NotificationService notificationService;

    public LoanResultHandler(LibraryEventBus eventBus,
                             NotificationService notificationService) {
        this.eventBus = eventBus;
        this.notificationService = notificationService;
    }

    public String handle(LoanResult result) {
        if (result instanceof LoanResult.Success success) {
            eventBus.publish(new LibraryEvent(
                    EventType.BOOK_BORROWED,
                    success.loan(),
                    Instant.now()
            ));

            return "Loan created successfully: " + success.loan().loanID();
        }

        if (result instanceof LoanResult.InsufficientCopies insufficientCopies) {
            return "Insufficient copies for book: "
                    + insufficientCopies.book().title()
                    + ". Requested: "
                    + insufficientCopies.requested()
                    + ", Available: "
                    + insufficientCopies.available();
        }

        if (result instanceof LoanResult.MemberSuspended suspended) {
            return "Member suspended: "
                    + suspended.member().name()
                    + ". Reason: "
                    + suspended.reason();
        }

        if (result instanceof LoanResult.FineExceeded fineExceeded) {
            notificationService.send(
                    fineExceeded.member(),
                    "Your outstanding fine is $"
                            + fineExceeded.outstandingFine()
                            + ". Please pay before borrowing new books."
            );

            return "Fine exceeded for member: " + fineExceeded.member().name();
        }

        throw new IllegalStateException("Unknown loan result type");
    }
}