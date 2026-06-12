package smartlib.concurrency;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import smartlib.domain.*;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookReturnPipelineTest {

    @Mock
    private NotificationStage.NotificationService notificationService;

    @Mock
    private PersistenceStage.LoanRepository loanRepository;

    private BookReturnPipeline pipeline;
    private List<PipelineStage> stages;

    @BeforeEach
    void setUp() {
        stages = List.of(
                new FineCalculationStage(),
                new NotificationStage(notificationService),
                new PersistenceStage(loanRepository)
        );
        pipeline = new BookReturnPipeline(4, 100, stages);
    }

    @AfterEach
    void tearDown() throws InterruptedException {
        pipeline.shutdown();
    }

    private Book buildBook(String isbn) {
        return new Book(isbn, "Test Book", "Author", "Fiction", 2020, 5);
    }

    private Member buildMember(String id) {
        return new Member(id, "Alice", "alice@test.com", "0000",
                MembershipType.STANDARD, LocalDate.now().minusYears(1));
    }

    private Loan buildOnTimeLoan(String loanId, Book book, Member member) {
        LocalDate loanDate = LocalDate.now().minusDays(10);
        LocalDate dueDate = LocalDate.now().plusDays(4);
        return new Loan(loanId, book, member, loanDate, dueDate);
    }

    private Loan buildOverdueLoan(String loanId, Book book, Member member) {
        LocalDate loanDate = LocalDate.now().minusDays(20);
        LocalDate dueDate = LocalDate.now().minusDays(5);
        return new Loan(loanId, book, member, loanDate, dueDate);
    }

    @Test
    void testOnTimeReturnCompletesWithNoFine() throws Exception {
        Book book = buildBook("ISBN-001");
        Member member = buildMember("M001");
        Loan loan = buildOnTimeLoan("L001", book, member);

        ReturnRequest request = new ReturnRequest("RR-001", loan, LocalDate.now());
        Future<ReturnRequest> future = pipeline.submitAndTrack(request);

        ReturnRequest completed = future.get(5, TimeUnit.SECONDS);

        assertEquals(ReturnRequest.Stage.COMPLETED, completed.getStage());
        assertEquals(0.0, completed.getFineAmount(), 0.001);
        verify(notificationService, times(1)).sendReturnConfirmation(eq(member), eq(0.0));
        verify(loanRepository, times(1)).save(eq(loan), eq(0.0));
    }

    @Test
    void testOverdueReturnCalculatesCorrectFine() throws Exception {
        Book book = buildBook("ISBN-002");
        Member member = buildMember("M002");
        Loan loan = buildOverdueLoan("L002", book, member);

        ReturnRequest request = new ReturnRequest("RR-002", loan, LocalDate.now());
        Future<ReturnRequest> future = pipeline.submitAndTrack(request);

        ReturnRequest completed = future.get(5, TimeUnit.SECONDS);

        assertEquals(ReturnRequest.Stage.COMPLETED, completed.getStage());
        assertEquals(2.50, completed.getFineAmount(), 0.001);
        verify(notificationService, times(1))
                .sendReturnConfirmation(eq(member), eq(2.50));
        verify(loanRepository, times(1)).save(eq(loan), eq(2.50));
    }

    @Test
    void testConcurrentReturnsAreAllProcessed() throws Exception {
        int numRequests = 50;
        CountDownLatch latch = new CountDownLatch(numRequests);
        AtomicInteger completedCount = new AtomicInteger(0);

        for (int i = 0; i < numRequests; i++) {
            Book book = buildBook("ISBN-C" + i);
            Member member = buildMember("M-C" + i);
            Loan loan = buildOnTimeLoan("L-C" + i, book, member);
            ReturnRequest request = new ReturnRequest("RR-C" + i, loan, LocalDate.now());

            CompletableFuture<ReturnRequest> f =
                    (CompletableFuture<ReturnRequest>) pipeline.submitAndTrack(request);
            f.whenComplete((r, ex) -> {
                if (ex == null && r.isCompleted()) completedCount.incrementAndGet();
                latch.countDown();
            });
        }

        boolean finished = latch.await(15, TimeUnit.SECONDS);

        assertTrue(finished, "Not all requests completed within timeout");
        assertEquals(numRequests, completedCount.get(),
                "All requests should be completed successfully");
    }

    @Test
    void testPipelineStagesExecuteInOrder() throws Exception {
        List<String> executionOrder = new CopyOnWriteArrayList<>();

        PipelineStage stage1 = request -> executionOrder.add("FINE");
        PipelineStage stage2 = request -> executionOrder.add("NOTIFY");
        PipelineStage stage3 = request -> executionOrder.add("PERSIST");

        BookReturnPipeline orderedPipeline =
                new BookReturnPipeline(1, 10, List.of(stage1, stage2, stage3));

        Book book = buildBook("ISBN-ORD");
        Member member = buildMember("M-ORD");
        Loan loan = buildOnTimeLoan("L-ORD", book, member);
        ReturnRequest request = new ReturnRequest("RR-ORD", loan, LocalDate.now());

        Future<ReturnRequest> future = orderedPipeline.submitAndTrack(request);
        future.get(5, TimeUnit.SECONDS);

        assertEquals(List.of("FINE", "NOTIFY", "PERSIST"), executionOrder,
                "Pipeline stages must execute in declared order");

        orderedPipeline.shutdown();
    }

    @Test
    void testFailedStageStopsRemainingStages() throws Exception {
        AtomicInteger notifyCallCount = new AtomicInteger(0);
        AtomicInteger persistCallCount = new AtomicInteger(0);

        PipelineStage failingStage = request -> {
            throw new RuntimeException("Simulated stage failure");
        };
        PipelineStage notifyStage = request -> notifyCallCount.incrementAndGet();
        PipelineStage persistStage = request -> persistCallCount.incrementAndGet();

        BookReturnPipeline failPipeline =
                new BookReturnPipeline(1, 10, List.of(failingStage, notifyStage, persistStage));

        Book book = buildBook("ISBN-FAIL");
        Member member = buildMember("M-FAIL");
        Loan loan = buildOnTimeLoan("L-FAIL", book, member);
        ReturnRequest request = new ReturnRequest("RR-FAIL", loan, LocalDate.now());

        Future<ReturnRequest> future = failPipeline.submitAndTrack(request);

        assertThrows(ExecutionException.class, () -> future.get(5, TimeUnit.SECONDS));
        assertEquals(0, notifyCallCount.get(), "Notify stage must not run after failure");
        assertEquals(0, persistCallCount.get(), "Persist stage must not run after failure");
        assertTrue(request.isFailed());
        assertTrue(request.getFailureReason().isPresent());

        failPipeline.shutdown();
    }

    @Test
    void testRequestMarkedFailedWithCorrectReason() throws Exception {
        String failureMessage = "Database connection lost";

        PipelineStage failingStage = request -> {
            throw new RuntimeException(failureMessage);
        };

        BookReturnPipeline failPipeline =
                new BookReturnPipeline(1, 10, List.of(failingStage));

        Book book = buildBook("ISBN-FR");
        Member member = buildMember("M-FR");
        Loan loan = buildOnTimeLoan("L-FR", book, member);
        ReturnRequest request = new ReturnRequest("RR-FR", loan, LocalDate.now());

        Future<ReturnRequest> future = failPipeline.submitAndTrack(request);

        assertThrows(ExecutionException.class, () -> future.get(5, TimeUnit.SECONDS));
        assertEquals(ReturnRequest.Stage.FAILED, request.getStage());
        assertEquals(failureMessage, request.getFailureReason().orElse(""));

        failPipeline.shutdown();
    }

    @Test
    void testSubmitToPipelineQueueSucceeds() {
        Book book = buildBook("ISBN-Q");
        Member member = buildMember("M-Q");
        Loan loan = buildOnTimeLoan("L-Q", book, member);
        ReturnRequest request = new ReturnRequest("RR-Q", loan, LocalDate.now());

        boolean accepted = pipeline.submit(request);

        assertTrue(accepted, "Pipeline should accept a valid return request");
    }

    @Test
    void testSubmitAfterShutdownThrowsException() throws InterruptedException {
        pipeline.shutdown();

        Book book = buildBook("ISBN-SD");
        Member member = buildMember("M-SD");
        Loan loan = buildOnTimeLoan("L-SD", book, member);
        ReturnRequest request = new ReturnRequest("RR-SD", loan, LocalDate.now());

        assertThrows(IllegalStateException.class, () -> pipeline.submit(request));
    }

    @Test
    void testProcessedCountIncreasesOnSuccess() throws Exception {
        Book book = buildBook("ISBN-CNT");
        Member member = buildMember("M-CNT");
        Loan loan = buildOnTimeLoan("L-CNT", book, member);
        ReturnRequest request = new ReturnRequest("RR-CNT", loan, LocalDate.now());

        Future<ReturnRequest> future = pipeline.submitAndTrack(request);
        future.get(5, TimeUnit.SECONDS);

        assertEquals(1, pipeline.getProcessedCount());
        assertEquals(0, pipeline.getFailedCount());
    }

    @Test
    void testFailedCountIncreasesOnFailure() throws Exception {
        PipelineStage failingStage = request -> {
            throw new RuntimeException("Forced failure");
        };

        BookReturnPipeline failPipeline =
                new BookReturnPipeline(1, 10, List.of(failingStage));

        Book book = buildBook("ISBN-FC");
        Member member = buildMember("M-FC");
        Loan loan = buildOnTimeLoan("L-FC", book, member);
        ReturnRequest request = new ReturnRequest("RR-FC", loan, LocalDate.now());

        Future<ReturnRequest> future = failPipeline.submitAndTrack(request);
        assertThrows(ExecutionException.class, () -> future.get(5, TimeUnit.SECONDS));

        assertEquals(0, failPipeline.getProcessedCount());
        assertEquals(1, failPipeline.getFailedCount());

        failPipeline.shutdown();
    }

    @Test
    void testHighOverdueFineNotification() throws Exception {
        Book book = buildBook("ISBN-HF");
        Member member = buildMember("M-HF");
        LocalDate loanDate = LocalDate.now().minusDays(50);
        LocalDate dueDate = LocalDate.now().minusDays(30);
        Loan loan = new Loan("L-HF", book, member, loanDate, dueDate);

        ReturnRequest request = new ReturnRequest("RR-HF", loan, LocalDate.now());
        Future<ReturnRequest> future = pipeline.submitAndTrack(request);

        ReturnRequest completed = future.get(5, TimeUnit.SECONDS);

        assertEquals(ReturnRequest.Stage.COMPLETED, completed.getStage());
        assertEquals(15.00, completed.getFineAmount(), 0.001);
        verify(notificationService, times(1))
                .sendReturnConfirmation(eq(member), eq(15.00));
    }

    @Test
    void testPremiumMemberOnTimeReturnHasNoFine() throws Exception {
        Member premiumMember = new Member("M-PM", "Bob", "bob@test.com", "1111",
                MembershipType.PREMIUM, LocalDate.now().minusYears(2));
        Book book = buildBook("ISBN-PM");
        LocalDate loanDate = LocalDate.now().minusDays(25);
        LocalDate dueDate = LocalDate.now().plusDays(3);
        Loan loan = new Loan("L-PM", book, premiumMember, loanDate, dueDate);

        ReturnRequest request = new ReturnRequest("RR-PM", loan, LocalDate.now());
        Future<ReturnRequest> future = pipeline.submitAndTrack(request);

        ReturnRequest completed = future.get(5, TimeUnit.SECONDS);

        assertEquals(ReturnRequest.Stage.COMPLETED, completed.getStage());
        assertEquals(0.0, completed.getFineAmount(), 0.001);
    }

    @Test
    void testReturnRequestInitialStageIsReceived() {
        Book book = buildBook("ISBN-INIT");
        Member member = buildMember("M-INIT");
        Loan loan = buildOnTimeLoan("L-INIT", book, member);

        ReturnRequest request = new ReturnRequest("RR-INIT", loan, LocalDate.now());

        assertEquals(ReturnRequest.Stage.RECEIVED, request.getStage());
        assertFalse(request.isFailed());
        assertFalse(request.isCompleted());
    }

    @Test
    void testMultipleBatchesProcessedSequentially() throws Exception {
        int batchSize = 10;
        int batches = 3;

        for (int b = 0; b < batches; b++) {
            List<Future<ReturnRequest>> futures = new java.util.ArrayList<>();
            for (int i = 0; i < batchSize; i++) {
                Book book = buildBook("ISBN-B" + b + "I" + i);
                Member member = buildMember("M-B" + b + "I" + i);
                Loan loan = buildOnTimeLoan("L-B" + b + "I" + i, book, member);
                ReturnRequest request =
                        new ReturnRequest("RR-B" + b + "I" + i, loan, LocalDate.now());
                futures.add(pipeline.submitAndTrack(request));
            }
            for (Future<ReturnRequest> f : futures) {
                ReturnRequest result = f.get(10, TimeUnit.SECONDS);
                assertEquals(ReturnRequest.Stage.COMPLETED, result.getStage());
            }
        }

        assertEquals((long) batchSize * batches, pipeline.getProcessedCount());
    }
}
