package smartlib.concurrent;

import smartlib.domain.Loan;
import smartlib.domain.LoanService;
import smartlib.patterns.behavioural.EventType;
import smartlib.patterns.behavioural.LibraryEvent;
import smartlib.patterns.behavioural.LibraryEventBus;
import smartlib.patterns.structural.NotificationService;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class BookReturnProcessor {

    private final ExecutorService pool;
    private final LoanService loanService;
    private final NotificationService notificationService;
    private final LibraryEventBus eventBus;

    private final AtomicInteger processedCount = new AtomicInteger(0);
    private final AtomicInteger failedCount = new AtomicInteger(0);

    public BookReturnProcessor(int threadCount,
                               LoanService loanService,
                               NotificationService notificationService,
                               LibraryEventBus eventBus) {

        if (threadCount < 1) {
            throw new IllegalArgumentException("Thread count must be at least 1");
        }

        this.pool = Executors.newFixedThreadPool(threadCount);
        this.loanService = loanService;
        this.notificationService = notificationService;
        this.eventBus = eventBus;
    }

    public CompletableFuture<ReturnResult> processReturn(String loanID) {
        return CompletableFuture
                .supplyAsync(() -> {
                    /*
                     * Returning the loan and calculating fine must be atomic.
                     * Our DefaultLoanService.returnLoan() already updates inventory
                     * and applies fine, so we protect this operation with synchronization.
                     */
                    synchronized (loanService) {
                        return loanService.returnLoan(loanID);
                    }
                }, pool)
                .thenApplyAsync(loan -> {
                    notificationService.send(
                            loan.member(),
                            "Your returned book '" + loan.book().title() + "' has been processed."
                    );

                    eventBus.publish(new LibraryEvent(
                            EventType.BOOK_RETURNED,
                            loan,
                            Instant.now()
                    ));

                    processedCount.incrementAndGet();

                    return ReturnResult.successful(loan);
                }, pool)
                .exceptionally(ex -> {
                    failedCount.incrementAndGet();
                    return ReturnResult.failed(loanID, ex);
                });
    }

    public List<ReturnResult> processBatch(List<String> loanIDs) {
        List<CompletableFuture<ReturnResult>> futures = loanIDs.stream()
                .map(this::processReturn)
                .toList();

        CompletableFuture<Void> allDone = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])
        );

        allDone.join();

        return futures.stream()
                .map(CompletableFuture::join)
                .toList();
    }

    public int processedCount() {
        return processedCount.get();
    }

    public int failedCount() {
        return failedCount.get();
    }

    public void shutdown() {
        pool.shutdown();

        try {
            if (!pool.awaitTermination(30, TimeUnit.SECONDS)) {
                pool.shutdownNow();
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            pool.shutdownNow();
        }
    }
}