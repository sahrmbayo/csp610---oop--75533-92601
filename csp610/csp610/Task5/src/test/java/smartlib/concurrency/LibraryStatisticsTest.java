package smartlib.concurrency;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("LibraryStatistics Tests")
class LibraryStatisticsTest {

    private LibraryStatistics statistics;

    @BeforeEach
    void setUp() {
        statistics = new LibraryStatistics();
    }

    // -------------------------------------------------------------------------
    // Initial State Tests
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Initial State")
    class InitialStateTests {

        @Test
        @DisplayName("Total loans issued starts at zero")
        void testInitialLoansIssuedIsZero() {
            assertEquals(0, statistics.getTotalLoansIssued());
        }

        @Test
        @DisplayName("Total returns processed starts at zero")
        void testInitialReturnsProcessedIsZero() {
            assertEquals(0, statistics.getTotalReturnsProcessed());
        }

        @Test
        @DisplayName("Total fines issued starts at zero")
        void testInitialFinesIssuedIsZero() {
            assertEquals(0, statistics.getTotalFinesIssued());
        }

        @Test
        @DisplayName("Total overdue returns starts at zero")
        void testInitialOverdueReturnsIsZero() {
            assertEquals(0, statistics.getTotalOverdueReturns());
        }

        @Test
        @DisplayName("Total fine amount starts at zero")
        void testInitialTotalFineAmountIsZero() {
            assertEquals(0.0, statistics.getTotalFineAmount(), 0.001);
        }

        @Test
        @DisplayName("All counters are zero on fresh instance")
        void testAllInitialValuesAreZero() {
            assertAll(
                    () -> assertEquals(0, statistics.getTotalLoansIssued()),
                    () -> assertEquals(0, statistics.getTotalReturnsProcessed()),
                    () -> assertEquals(0, statistics.getTotalFinesIssued()),
                    () -> assertEquals(0, statistics.getTotalOverdueReturns()),
                    () -> assertEquals(0.0, statistics.getTotalFineAmount(), 0.001)
            );
        }
    }

    // -------------------------------------------------------------------------
    // Single-Threaded Increment Tests
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Single-Threaded Recording")
    class SingleThreadedRecordingTests {

        @Test
        @DisplayName("recordLoanIssued increments counter by one each call")
        void testRecordLoanIssuedIncrementsCorrectly() {
            statistics.recordLoanIssued();
            assertEquals(1, statistics.getTotalLoansIssued());

            statistics.recordLoanIssued();
            assertEquals(2, statistics.getTotalLoansIssued());

            statistics.recordLoanIssued();
            assertEquals(3, statistics.getTotalLoansIssued());
        }

        @Test
        @DisplayName("recordReturnProcessed increments counter by one each call")
        void testRecordReturnProcessedIncrementsCorrectly() {
            statistics.recordReturnProcessed();
            assertEquals(1, statistics.getTotalReturnsProcessed());

            statistics.recordReturnProcessed();
            assertEquals(2, statistics.getTotalReturnsProcessed());
        }

        @Test
        @DisplayName("recordOverdueReturn increments counter by one each call")
        void testRecordOverdueReturnIncrementsCorrectly() {
            statistics.recordOverdueReturn();
            assertEquals(1, statistics.getTotalOverdueReturns());

            statistics.recordOverdueReturn();
            statistics.recordOverdueReturn();
            assertEquals(3, statistics.getTotalOverdueReturns());
        }

        @Test
        @DisplayName("recordFineIssued increments fine count by one")
        void testRecordFineIssuedIncrementsCount() {
            statistics.recordFineIssued(2.50);
            assertEquals(1, statistics.getTotalFinesIssued());

            statistics.recordFineIssued(1.00);
            assertEquals(2, statistics.getTotalFinesIssued());
        }

        @Test
        @DisplayName("recordFineIssued accumulates total fine amount correctly")
        void testRecordFineIssuedAccumulatesAmount() {
            statistics.recordFineIssued(2.50);
            assertEquals(2.50, statistics.getTotalFineAmount(), 0.001);

            statistics.recordFineIssued(5.00);
            assertEquals(7.50, statistics.getTotalFineAmount(), 0.001);

            statistics.recordFineIssued(0.50);
            assertEquals(8.00, statistics.getTotalFineAmount(), 0.001);
        }

        @Test
        @DisplayName("Minimum fine of $0.50 recorded correctly")
        void testMinimumFineRecordedCorrectly() {
            statistics.recordFineIssued(0.50);

            assertEquals(1, statistics.getTotalFinesIssued());
            assertEquals(0.50, statistics.getTotalFineAmount(), 0.001);
        }

        @Test
        @DisplayName("Large fine amount is recorded accurately")
        void testLargeFineAmountRecordedAccurately() {
            statistics.recordFineIssued(999.99);

            assertEquals(1, statistics.getTotalFinesIssued());
            assertEquals(999.99, statistics.getTotalFineAmount(), 0.001);
        }

        @Test
        @DisplayName("Zero fine amount is recorded without incrementing amount")
        void testZeroFineAmountRecorded() {
            statistics.recordFineIssued(0.0);

            assertEquals(1, statistics.getTotalFinesIssued());
            assertEquals(0.0, statistics.getTotalFineAmount(), 0.001);
        }

        @Test
        @DisplayName("Multiple fine amounts accumulate to correct total")
        void testMultipleFinesAccumulateCorrectly() {
            double[] fines = {0.50, 1.00, 1.50, 2.00, 2.50, 3.00};
            double expectedTotal = 0.0;

            for (double fine : fines) {
                statistics.recordFineIssued(fine);
                expectedTotal += fine;
            }

            assertEquals(fines.length, statistics.getTotalFinesIssued());
            assertEquals(expectedTotal, statistics.getTotalFineAmount(), 0.001);
        }

        @ParameterizedTest
        @ValueSource(ints = {1, 5, 10, 25, 50, 100})
        @DisplayName("recordLoanIssued called N times results in count of N")
        void testRecordLoanIssuedNTimes(int n) {
            for (int i = 0; i < n; i++) {
                statistics.recordLoanIssued();
            }
            assertEquals(n, statistics.getTotalLoansIssued());
        }

        @ParameterizedTest
        @ValueSource(ints = {1, 5, 10, 25, 50, 100})
        @DisplayName("recordReturnProcessed called N times results in count of N")
        void testRecordReturnProcessedNTimes(int n) {
            for (int i = 0; i < n; i++) {
                statistics.recordReturnProcessed();
            }
            assertEquals(n, statistics.getTotalReturnsProcessed());
        }

        @Test
        @DisplayName("All counters independently track their own values")
        void testAllCountersAreIndependent() {
            statistics.recordLoanIssued();
            statistics.recordLoanIssued();

            statistics.recordReturnProcessed();

            statistics.recordOverdueReturn();
            statistics.recordOverdueReturn();
            statistics.recordOverdueReturn();

            statistics.recordFineIssued(1.50);
            statistics.recordFineIssued(2.00);

            assertAll(
                    () -> assertEquals(2, statistics.getTotalLoansIssued()),
                    () -> assertEquals(1, statistics.getTotalReturnsProcessed()),
                    () -> assertEquals(3, statistics.getTotalOverdueReturns()),
                    () -> assertEquals(2, statistics.getTotalFinesIssued()),
                    () -> assertEquals(3.50, statistics.getTotalFineAmount(), 0.001)
            );
        }
    }

    // -------------------------------------------------------------------------
    // Reset Tests
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Reset Behaviour")
    class ResetTests {

        @Test
        @DisplayName("reset clears all counters to zero")
        void testResetClearsAllCounters() {
            statistics.recordLoanIssued();
            statistics.recordReturnProcessed();
            statistics.recordOverdueReturn();
            statistics.recordFineIssued(10.00);

            statistics.reset();

            assertAll(
                    () -> assertEquals(0, statistics.getTotalLoansIssued()),
                    () -> assertEquals(0, statistics.getTotalReturnsProcessed()),
                    () -> assertEquals(0, statistics.getTotalFinesIssued()),
                    () -> assertEquals(0, statistics.getTotalOverdueReturns()),
                    () -> assertEquals(0.0, statistics.getTotalFineAmount(), 0.001)
            );
        }

        @Test
        @DisplayName("reset on fresh instance leaves all counters at zero")
        void testResetOnFreshInstanceIsNoOp() {
            statistics.reset();

            assertAll(
                    () -> assertEquals(0, statistics.getTotalLoansIssued()),
                    () -> assertEquals(0, statistics.getTotalReturnsProcessed()),
                    () -> assertEquals(0, statistics.getTotalFinesIssued()),
                    () -> assertEquals(0, statistics.getTotalOverdueReturns()),
                    () -> assertEquals(0.0, statistics.getTotalFineAmount(), 0.001)
            );
        }

        @Test
        @DisplayName("Counters can be incremented again after reset")
        void testCountersUsableAfterReset() {
            statistics.recordLoanIssued();
            statistics.recordLoanIssued();
            statistics.recordFineIssued(5.00);

            statistics.reset();

            statistics.recordLoanIssued();
            statistics.recordFineIssued(2.50);

            assertEquals(1, statistics.getTotalLoansIssued());
            assertEquals(1, statistics.getTotalFinesIssued());
            assertEquals(2.50, statistics.getTotalFineAmount(), 0.001);
        }

        @Test
        @DisplayName("Multiple sequential resets keep counters at zero")
        void testMultipleResetsKeepCountersAtZero() {
            statistics.recordLoanIssued();
            statistics.reset();
            statistics.reset();
            statistics.reset();

            assertEquals(0, statistics.getTotalLoansIssued());
        }

        @Test
        @DisplayName("reset clears large accumulated fine amount to zero")
        void testResetClearsLargeAccumulatedFineAmount() {
            for (int i = 0; i < 1000; i++) {
                statistics.recordFineIssued(0.50);
            }

            assertEquals(500.00, statistics.getTotalFineAmount(), 0.001);

            statistics.reset();

            assertEquals(0.0, statistics.getTotalFineAmount(), 0.001);
            assertEquals(0, statistics.getTotalFinesIssued());
        }
    }

    // -------------------------------------------------------------------------
    // toString Tests
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("toString Representation")
    class ToStringTests {

        @Test
        @DisplayName("toString contains loans issued value")
        void testToStringContainsLoansIssued() {
            statistics.recordLoanIssued();
            statistics.recordLoanIssued();

            String result = statistics.toString();

            assertTrue(result.contains("loansIssued=2"),
                    "toString should contain loansIssued=2 but was: " + result);
        }

        @Test
        @DisplayName("toString contains returns processed value")
        void testToStringContainsReturnsProcessed() {
            statistics.recordReturnProcessed();

            String result = statistics.toString();

            assertTrue(result.contains("returnsProcessed=1"),
                    "toString should contain returnsProcessed=1 but was: " + result);
        }

        @Test
        @DisplayName("toString contains fines issued value")
        void testToStringContainsFinesIssued() {
            statistics.recordFineIssued(3.00);
            statistics.recordFineIssued(2.00);

            String result = statistics.toString();

            assertTrue(result.contains("finesIssued=2"),
                    "toString should contain finesIssued=2 but was: " + result);
        }

        @Test
        @DisplayName("toString contains overdue returns value")
        void testToStringContainsOverdueReturns() {
            statistics.recordOverdueReturn();
            statistics.recordOverdueReturn();
            statistics.recordOverdueReturn();

            String result = statistics.toString();

            assertTrue(result.contains("overdueReturns=3"),
                    "toString should contain overdueReturns=3 but was: " + result);
        }

        @Test
        @DisplayName("toString contains formatted fine amount")
        void testToStringContainsFormattedFineAmount() {
            statistics.recordFineIssued(7.50);

            String result = statistics.toString();

            assertTrue(result.contains("$7.50"),
                    "toString should contain $7.50 but was: " + result);
        }

        @Test
        @DisplayName("toString on fresh instance shows all zeros")
        void testToStringOnFreshInstanceShowsZeros() {
            String result = statistics.toString();

            assertAll(
                    () -> assertTrue(result.contains("loansIssued=0")),
                    () -> assertTrue(result.contains("returnsProcessed=0")),
                    () -> assertTrue(result.contains("finesIssued=0")),
                    () -> assertTrue(result.contains("overdueReturns=0")),
                    () -> assertTrue(result.contains("$0.00"))
            );
        }

        @Test
        @DisplayName("toString is not null or empty")
        void testToStringIsNotNullOrEmpty() {
            String result = statistics.toString();

            assertNotNull(result);
            assertFalse(result.isBlank());
        }
    }

    // -------------------------------------------------------------------------
    // Concurrent Access Tests
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Concurrent Access and Thread Safety")
    class ConcurrentAccessTests {

        @Test
        @DisplayName("Concurrent loan recording produces accurate count")
        void testConcurrentLoanRecordingIsAccurate() throws InterruptedException {
            int threadCount = 20;
            int recordsPerThread = 100;
            ExecutorService executor = Executors.newFixedThreadPool(threadCount);
            CountDownLatch latch = new CountDownLatch(threadCount);

            for (int t = 0; t < threadCount; t++) {
                executor.submit(() -> {
                    try {
                        for (int i = 0; i < recordsPerThread; i++) {
                            statistics.recordLoanIssued();
                        }
                    } finally {
                        latch.countDown();
                    }
                });
            }

            latch.await(10, TimeUnit.SECONDS);
            executor.shutdown();

            assertEquals((long) threadCount * recordsPerThread,
                    statistics.getTotalLoansIssued(),
                    "Concurrent loan recording must yield exact count");
        }

        @Test
        @DisplayName("Concurrent return recording produces accurate count")
        void testConcurrentReturnRecordingIsAccurate() throws InterruptedException {
            int threadCount = 20;
            int recordsPerThread = 100;
            ExecutorService executor = Executors.newFixedThreadPool(threadCount);
            CountDownLatch latch = new CountDownLatch(threadCount);

            for (int t = 0; t < threadCount; t++) {
                executor.submit(() -> {
                    try {
                        for (int i = 0; i < recordsPerThread; i++) {
                            statistics.recordReturnProcessed();
                        }
                    } finally {
                        latch.countDown();
                    }
                });
            }

            latch.await(10, TimeUnit.SECONDS);
            executor.shutdown();

            assertEquals((long) threadCount * recordsPerThread,
                    statistics.getTotalReturnsProcessed(),
                    "Concurrent return recording must yield exact count");
        }

        @Test
        @DisplayName("Concurrent overdue return recording produces accurate count")
        void testConcurrentOverdueReturnRecordingIsAccurate() throws InterruptedException {
            int threadCount = 15;
            int recordsPerThread = 200;
            ExecutorService executor = Executors.newFixedThreadPool(threadCount);
            CountDownLatch latch = new CountDownLatch(threadCount);

            for (int t = 0; t < threadCount; t++) {
                executor.submit(() -> {
                    try {
                        for (int i = 0; i < recordsPerThread; i++) {
                            statistics.recordOverdueReturn();
                        }
                    } finally {
                        latch.countDown();
                    }
                });
            }

            latch.await(10, TimeUnit.SECONDS);
            executor.shutdown();

            assertEquals((long) threadCount * recordsPerThread,
                    statistics.getTotalOverdueReturns(),
                    "Concurrent overdue return recording must yield exact count");
        }

        @Test
        @DisplayName("Concurrent fine recording produces accurate count and amount")
        void testConcurrentFineRecordingIsAccurate() throws InterruptedException {
            int threadCount = 10;
            int finesPerThread = 100;
            double finePerRecord = 0.50;
            ExecutorService executor = Executors.newFixedThreadPool(threadCount);
            CountDownLatch latch = new CountDownLatch(threadCount);

            for (int t = 0; t < threadCount; t++) {
                executor.submit(() -> {
                    try {
                        for (int i = 0; i < finesPerThread; i++) {
                            statistics.recordFineIssued(finePerRecord);
                        }
                    } finally {
                        latch.countDown();
                    }
                });
            }

            latch.await(10, TimeUnit.SECONDS);
            executor.shutdown();

            long expectedCount = (long) threadCount * finesPerThread;
            double expectedAmount = expectedCount * finePerRecord;

            assertEquals(expectedCount, statistics.getTotalFinesIssued(),
                    "Concurrent fine count must be accurate");
            assertEquals(expectedAmount, statistics.getTotalFineAmount(), 0.01,
                    "Concurrent fine amount must be accurate");
        }

        @Test
        @DisplayName("Concurrent mixed operations produce accurate results")
        void testConcurrentMixedOperationsAreAccurate() throws InterruptedException {
            int threadCount = 16;
            int operationsPerThread = 50;
            ExecutorService executor = Executors.newFixedThreadPool(threadCount);
            CountDownLatch latch = new CountDownLatch(threadCount);

            for (int t = 0; t < threadCount; t++) {
                final int threadId = t;
                executor.submit(() -> {
                    try {
                        for (int i = 0; i < operationsPerThread; i++) {
                            switch (threadId % 4) {
                                case 0 -> statistics.recordLoanIssued();
                                case 1 -> statistics.recordReturnProcessed();
                                case 2 -> statistics.recordOverdueReturn();
                                case 3 -> statistics.recordFineIssued(0.50);
                            }
                        }
                    } finally {
                        latch.countDown();
                    }
                });
            }

            latch.await(10, TimeUnit.SECONDS);
            executor.shutdown();

            long threadsPerOperation = threadCount / 4;
            long expectedPerCounter = threadsPerOperation * operationsPerThread;

            assertAll(
                    () -> assertEquals(expectedPerCounter,
                            statistics.getTotalLoansIssued(),
                            "Loan count mismatch under concurrent mixed ops"),
                    () -> assertEquals(expectedPerCounter,
                            statistics.getTotalReturnsProcessed(),
                            "Returns count mismatch under concurrent mixed ops"),
                    () -> assertEquals(expectedPerCounter,
                            statistics.getTotalOverdueReturns(),
                            "Overdue returns count mismatch under concurrent mixed ops"),
                    () -> assertEquals(expectedPerCounter,
                            statistics.getTotalFinesIssued(),
                            "Fine count mismatch under concurrent mixed ops"),
                    () -> assertEquals(expectedPerCounter * 0.50,
                            statistics.getTotalFineAmount(), 0.01,
                            "Fine amount mismatch under concurrent mixed ops")
            );
        }

        @Test
        @DisplayName("Concurrent reset and record does not cause negative counters")
        void testConcurrentResetAndRecordDoesNotCauseNegativeCounters()
                throws InterruptedException {

            int writerThreads = 8;
            int resetThreads = 2;
            int totalThreads = writerThreads + resetThreads;
            ExecutorService executor = Executors.newFixedThreadPool(totalThreads);
            CountDownLatch latch = new CountDownLatch(totalThreads);

            for (int t = 0; t < writerThreads; t++) {
                executor.submit(() -> {
                    try {
                        for (int i = 0; i < 100; i++) {
                            statistics.recordLoanIssued();
                            statistics.recordReturnProcessed();
                            statistics.recordFineIssued(0.50);
                        }
                    } finally {
                        latch.countDown();
                    }
                });
            }

            for (int t = 0; t < resetThreads; t++) {
                executor.submit(() -> {
                    try {
                        for (int i = 0; i < 20; i++) {
                            statistics.reset();
                            Thread.yield();
                        }
                    } finally {
                        latch.countDown();
                    }
                });
            }

            latch.await(15, TimeUnit.SECONDS);
            executor.shutdown();

            assertTrue(statistics.getTotalLoansIssued() >= 0,
                    "Loan count must never be negative");
            assertTrue(statistics.getTotalReturnsProcessed() >= 0,
                    "Returns count must never be negative");
            assertTrue(statistics.getTotalFinesIssued() >= 0,
                    "Fine count must never be negative");
            assertTrue(statistics.getTotalFineAmount() >= 0.0,
                    "Fine amount must never be negative");
        }

        @Test
        @DisplayName("High-contention concurrent recording completes without exception")
        void testHighContentionConcurrentRecordingCompletesCleanly()
                throws InterruptedException {

            int threadCount = 50;
            int recordsPerThread = 500;
            ExecutorService executor = Executors.newFixedThreadPool(threadCount);
            CountDownLatch startGate = new CountDownLatch(1);
            CountDownLatch endLatch = new CountDownLatch(threadCount);
            AtomicBoolean exceptionOccurred = new AtomicBoolean(false);

            for (int t = 0; t < threadCount; t++) {
                executor.submit(() -> {
                    try {
                        startGate.await();
                        for (int i = 0; i < recordsPerThread; i++) {
                            statistics.recordLoanIssued();
                            statistics.recordReturnProcessed();
                            statistics.recordOverdueReturn();
                            statistics.recordFineIssued(0.50);
                        }
                    } catch (Exception e) {
                        exceptionOccurred.set(true);
                    } finally {
                        endLatch.countDown();
                    }
                });
            }

            startGate.countDown();
            endLatch.await(20, TimeUnit.SECONDS);
            executor.shutdown();

            assertFalse(exceptionOccurred.get(),
                    "No exceptions should occur under high contention");

            long expected = (long) threadCount * recordsPerThread;
            assertEquals(expected, statistics.getTotalLoansIssued());
            assertEquals(expected, statistics.getTotalReturnsProcessed());
            assertEquals(expected, statistics.getTotalOverdueReturns());
            assertEquals(expected, statistics.getTotalFinesIssued());
            assertEquals(expected * 0.50, statistics.getTotalFineAmount(), 0.01);
        }

        @Test
        @DisplayName("Concurrent fine recording with varying amounts sums correctly")
        void testConcurrentFineRecordingWithVaryingAmounts() throws InterruptedException {
            int threadCount = 10;
            ExecutorService executor = Executors.newFixedThreadPool(threadCount);
            CountDownLatch latch = new CountDownLatch(threadCount);
            List<Double> fineAmounts = List.of(
                    0.50, 1.00, 1.50, 2.00, 2.50,
                    3.00, 3.50, 4.00, 4.50, 5.00
            );

            double expectedTotal = fineAmounts.stream()
                    .mapToDouble(Double::doubleValue)
                    .sum();

            for (int t = 0; t < threadCount; t++) {
                final double amount = fineAmounts.get(t);
                executor.submit(() -> {
                    try {
                        statistics.recordFineIssued(amount);
                    } finally {
                        latch.countDown();
                    }
                });
            }

            latch.await(10, TimeUnit.SECONDS);
            executor.shutdown();

            assertEquals(threadCount, statistics.getTotalFinesIssued());
            assertEquals(expectedTotal, statistics.getTotalFineAmount(), 0.001);
        }

        @Test
        @DisplayName("Statistics remain consistent after concurrent operations and reset")
        void testStatisticsConsistentAfterConcurrentOpsAndReset()
                throws InterruptedException {

            int threadCount = 10;
            int iterations = 100;
            ExecutorService executor = Executors.newFixedThreadPool(threadCount);
            CountDownLatch latch = new CountDownLatch(threadCount);

            for (int t = 0; t < threadCount; t++) {
                executor.submit(() -> {
                    try {
                        for (int i = 0; i < iterations; i++) {
                            statistics.recordLoanIssued();
                            statistics.recordFineIssued(1.00);
                        }
                    } finally {
                        latch.countDown();
                    }
                });
            }

            latch.await(10, TimeUnit.SECONDS);
            executor.shutdown();

            statistics.reset();

            assertAll(
                    () -> assertEquals(0, statistics.getTotalLoansIssued()),
                    () -> assertEquals(0, statistics.getTotalFinesIssued()),
                    () -> assertEquals(0.0, statistics.getTotalFineAmount(), 0.001)
            );

            statistics.recordLoanIssued();
            statistics.recordFineIssued(3.50);

            assertEquals(1, statistics.getTotalLoansIssued());
            assertEquals(1, statistics.getTotalFinesIssued());
            assertEquals(3.50, statistics.getTotalFineAmount(), 0.001);
        }
    }

    // -------------------------------------------------------------------------
    // Business Rule Validation Tests
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Business Rule Scenarios")
    class BusinessRuleScenarioTests {

        @Test
        @DisplayName("Standard member 14-day overdue fine calculates to correct total")
        void testStandardMemberOverdueFineAccumulation() {
            long overdueDays = 20;
            double dailyRate = 0.50;
            double expectedFine = overdueDays * dailyRate;

            statistics.recordFineIssued(expectedFine);
            statistics.recordOverdueReturn();

            assertEquals(1, statistics.getTotalFinesIssued());
            assertEquals(expectedFine, statistics.getTotalFineAmount(), 0.001);
            assertEquals(1, statistics.getTotalOverdueReturns());
        }

        @Test
        @DisplayName("Member exceeding $10 fine threshold is captured in statistics")
        void testFineThresholdExceeded() {
            statistics.recordFineIssued(5.00);
            statistics.recordFineIssued(5.50);

            assertTrue(statistics.getTotalFineAmount() > 10.00,
                    "Total fine should exceed $10 threshold");
        }

        @Test
        @DisplayName("Complete loan lifecycle is captured across all counters")
        void testCompleteLoanLifecycleStatistics() {
            statistics.recordLoanIssued();
            statistics.recordReturnProcessed();
            statistics.recordOverdueReturn();
            statistics.recordFineIssued(3.50);

            assertAll(
                    () -> assertEquals(1, statistics.getTotalLoansIssued()),
                    () -> assertEquals(1, statistics.getTotalReturnsProcessed()),
                    () -> assertEquals(1, statistics.getTotalOverdueReturns()),
                    () -> assertEquals(1, statistics.getTotalFinesIssued()),
                    () -> assertEquals(3.50, statistics.getTotalFineAmount(), 0.001)
            );
        }

        @Test
        @DisplayName("Multiple members with fines accumulate statistics correctly")
        void testMultipleMemberFineAccumulation() {
            double[][] memberFines = {
                    {2.00, 1.50},
                    {5.00},
                    {0.50, 0.50, 1.00},
                    {3.00}
            };

            double expectedTotal = 0.0;
            int expectedCount = 0;

            for (double[] fines : memberFines) {
                for (double fine : fines) {
                    statistics.recordFineIssued(fine);
                    expectedTotal += fine;
                    expectedCount++;
                }
                statistics.recordOverdueReturn();
                statistics.recordReturnProcessed();
            }

            assertEquals(memberFines.length, statistics.getTotalOverdueReturns());
            assertEquals(memberFines.length, statistics.getTotalReturnsProcessed());
            assertEquals(expectedCount, statistics.getTotalFinesIssued());
            assertEquals(expectedTotal, statistics.getTotalFineAmount(), 0.001);
        }

        @Test
        @DisplayName("Loan count matches sum of on-time and overdue returns")
        void testLoanCountMatchesReturnTypes() {
            int onTimeReturns = 7;
            int overdueReturns = 3;
            int totalLoans = onTimeReturns + overdueReturns;

            for (int i = 0; i < onTimeReturns; i++) {
                statistics.recordLoanIssued();
                statistics.recordReturnProcessed();
            }
            for (int i = 0; i < overdueReturns; i++) {
                statistics.recordLoanIssued();
                statistics.recordOverdueReturn();
            }

            assertEquals(totalLoans, statistics.getTotalLoansIssued(),
                    "Total loans should equal on-time plus overdue returns");
        }
    }
}