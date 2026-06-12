package smartlib.concurrent;

import org.junit.jupiter.api.Test;
import smartlib.domain.Book;
import smartlib.domain.DefaultLoanService;
import smartlib.domain.InMemoryRepository;
import smartlib.domain.Loan;
import smartlib.domain.LoanService;
import smartlib.domain.Member;
import smartlib.domain.MembershipType;
import smartlib.domain.NotificationChannel;
import smartlib.domain.Repository;
import smartlib.patterns.behavioural.AuditLogListener;
import smartlib.patterns.behavioural.LibraryEventBus;
import smartlib.patterns.structural.NotificationService;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class BookReturnProcessorTest {

    @Test
    void processReturnShouldReturnLoanNotifyMemberAndPublishEvent() {
        Repository<Loan, String> loanRepository =
                new InMemoryRepository<>(Loan::loanID);

        LoanService loanService = new DefaultLoanService(loanRepository);

        Member member = new Member(
                "M001",
                "Sahr Mbayo",
                "mbayo262@gmail.com",
                "075088079",
                MembershipType.STANDARD,
                LocalDate.now(),
                NotificationChannel.EMAIL
        );

        Book book = new Book(
                "ISBN001",
                "Java Concurrency",
                "Author A",
                "Programming",
                2026,
                1,
                0
        );

        Loan loan = new Loan(
                "L001",
                book,
                member,
                LocalDate.now().minusDays(10),
                LocalDate.now().plusDays(4)
        );

        loanRepository.save(loan);

        AtomicInteger notificationCount = new AtomicInteger(0);

        NotificationService notificationService = (recipient, message) ->
                notificationCount.incrementAndGet();

        LibraryEventBus eventBus = new LibraryEventBus();
        AuditLogListener auditLogListener = new AuditLogListener();
        eventBus.subscribe(auditLogListener);

        BookReturnProcessor processor = new BookReturnProcessor(
                2,
                loanService,
                notificationService,
                eventBus
        );

        ReturnResult result = processor.processReturn("L001").join();

        processor.shutdown();

        assertTrue(result.success());
        assertEquals("L001", result.loanID());
        assertEquals(1, notificationCount.get());
        assertEquals(1, auditLogListener.getAuditTrail().size());
        assertEquals(1, book.getAvailableCopies());
    }

    @Test
    void processBatchShouldProcessMultipleReturns() {
        Repository<Loan, String> loanRepository =
                new InMemoryRepository<>(Loan::loanID);

        LoanService loanService = new DefaultLoanService(loanRepository);

        Member member = new Member(
                "M002",
                "SBM",
                "sbmbayo02@gmail.com",
                "090977484",
                MembershipType.STUDENT,
                LocalDate.now(),
                NotificationChannel.EMAIL
        );

        Book book1 = new Book("ISBN001", "Book One", "Author A", "CS", 2020, 1, 0);
        Book book2 = new Book("ISBN002", "Book Two", "Author B", "CS", 2021, 1, 0);

        Loan loan1 = new Loan(
                "L001",
                book1,
                member,
                LocalDate.now().minusDays(5),
                LocalDate.now().plusDays(5)
        );

        Loan loan2 = new Loan(
                "L002",
                book2,
                member,
                LocalDate.now().minusDays(5),
                LocalDate.now().plusDays(5)
        );

        loanRepository.save(loan1);
        loanRepository.save(loan2);

        NotificationService notificationService = (recipient, message) -> {};

        LibraryEventBus eventBus = new LibraryEventBus();

        BookReturnProcessor processor = new BookReturnProcessor(
                3,
                loanService,
                notificationService,
                eventBus
        );

        List<ReturnResult> results = processor.processBatch(List.of("L001", "L002"));

        processor.shutdown();

        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(ReturnResult::success));
        assertEquals(2, processor.processedCount());
        assertEquals(0, processor.failedCount());
        assertEquals(1, book1.getAvailableCopies());
        assertEquals(1, book2.getAvailableCopies());
    }

    @Test
    void processReturnShouldReturnFailedResultForInvalidLoanId() {
        Repository<Loan, String> loanRepository =
                new InMemoryRepository<>(Loan::loanID);

        LoanService loanService = new DefaultLoanService(loanRepository);

        NotificationService notificationService = (recipient, message) -> {};

        LibraryEventBus eventBus = new LibraryEventBus();

        BookReturnProcessor processor = new BookReturnProcessor(
                2,
                loanService,
                notificationService,
                eventBus
        );

        ReturnResult result = processor.processReturn("UNKNOWN").join();

        processor.shutdown();

        assertFalse(result.success());
        assertEquals("UNKNOWN", result.loanID());
        assertNotNull(result.error());
        assertEquals(0, processor.processedCount());
        assertEquals(1, processor.failedCount());
    }
}