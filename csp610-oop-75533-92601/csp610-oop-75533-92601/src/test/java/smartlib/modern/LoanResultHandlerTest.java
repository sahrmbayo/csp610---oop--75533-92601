package smartlib.modern;

import org.junit.jupiter.api.Test;
import smartlib.domain.Book;
import smartlib.domain.Loan;
import smartlib.domain.Member;
import smartlib.domain.MembershipType;
import smartlib.domain.NotificationChannel;
import smartlib.patterns.behavioural.AuditLogListener;
import smartlib.patterns.behavioural.LibraryEventBus;
import smartlib.patterns.structural.NotificationService;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class LoanResultHandlerTest {

    @Test
    void successResultShouldPublishBookBorrowedEvent() {
        LibraryEventBus eventBus = new LibraryEventBus();
        AuditLogListener auditLogListener = new AuditLogListener();
        eventBus.subscribe(auditLogListener);

        NotificationService notificationService = (recipient, message) -> {};

        LoanResultHandler handler = new LoanResultHandler(eventBus, notificationService);

        Member member = createMember("M001", MembershipType.STANDARD);

        Book book = new Book(
                "ISBN001",
                "Modern Java Programming",
                "Joshua Bloch",
                "Programming",
                2018,
                2,
                2
        );

        Loan loan = new Loan(
                "L001",
                book,
                member,
                LocalDate.now(),
                LocalDate.now().plusDays(14)
        );

        String response = handler.handle(new LoanResult.Success(loan));

        assertTrue(response.contains("Loan created successfully"));
        assertEquals(1, auditLogListener.getAuditTrail().size());
    }

    @Test
    void insufficientCopiesResultShouldReturnClearMessage() {
        LibraryEventBus eventBus = new LibraryEventBus();
        NotificationService notificationService = (recipient, message) -> {};

        LoanResultHandler handler = new LoanResultHandler(eventBus, notificationService);

        Book book = new Book(
                "ISBN002",
                "OOP Techniques",
                "A. J. Fofanah",
                "Computer Science",
                2026,
                1,
                0
        );

        String response = handler.handle(
                new LoanResult.InsufficientCopies(book, 1, 0)
        );

        assertTrue(response.contains("Insufficient copies"));
        assertTrue(response.contains("Requested: 1"));
        assertTrue(response.contains("Available: 0"));
    }

    @Test
    void memberSuspendedResultShouldReturnSuspensionMessage() {
        LibraryEventBus eventBus = new LibraryEventBus();
        NotificationService notificationService = (recipient, message) -> {};

        LoanResultHandler handler = new LoanResultHandler(eventBus, notificationService);

        Member member = createMember("M002", MembershipType.STUDENT);

        String response = handler.handle(
                new LoanResult.MemberSuspended(member, "Account under review")
        );

        assertTrue(response.contains("Member suspended"));
        assertTrue(response.contains("Account under review"));
    }

    @Test
    void fineExceededResultShouldSendNotification() {
        LibraryEventBus eventBus = new LibraryEventBus();

        AtomicInteger notificationCount = new AtomicInteger(0);

        NotificationService notificationService = (recipient, message) ->
                notificationCount.incrementAndGet();

        LoanResultHandler handler = new LoanResultHandler(eventBus, notificationService);

        Member member = createMember("M003", MembershipType.PREMIUM);

        String response = handler.handle(
                new LoanResult.FineExceeded(member, 15.00, 10.00)
        );

        assertTrue(response.contains("Fine exceeded"));
        assertEquals(1, notificationCount.get());
    }

    private Member createMember(String id, MembershipType type) {
        return new Member(
                id,
                "Sahr Mbayo",
                "mbayo262@gmail.com",
                "075088079",
                type,
                LocalDate.now(),
                NotificationChannel.EMAIL
        );
    }
}