package smartlib.concurrency;

import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

public class BookReturnPipeline implements AutoCloseable {

    private final BlockingQueue<ReturnRequest> incomingQueue;
    private final List<PipelineStage> stages;
    private final ExecutorService workerPool;
    private final ExecutorService dispatcherExecutor;
    private final AtomicLong processedCount;
    private final AtomicLong failedCount;
    private volatile boolean running;

    public BookReturnPipeline(int workerCount, int queueCapacity, List<PipelineStage> stages) {
        this.incomingQueue = new LinkedBlockingQueue<>(queueCapacity);
        this.stages = List.copyOf(stages);
        this.workerPool = new ThreadPoolExecutor(
                workerCount,
                workerCount,
                60L, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(),
                r -> {
                    Thread t = new Thread(r, "return-worker-" + r.hashCode());
                    t.setDaemon(true);
                    return t;
                }
        );
        this.dispatcherExecutor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "return-dispatcher");
            t.setDaemon(true);
            return t;
        });
        this.processedCount = new AtomicLong(0);
        this.failedCount = new AtomicLong(0);
        this.running = true;
        startDispatcher();
    }

    private void startDispatcher() {
        dispatcherExecutor.submit(() -> {
            while (running || !incomingQueue.isEmpty()) {
                try {
                    ReturnRequest request = incomingQueue.poll(200, TimeUnit.MILLISECONDS);
                    if (request != null) {
                        workerPool.submit(() -> {
                            ReturnProcessor processor = new ReturnProcessor(request, stages);
                            processor.run();
                            if (request.isFailed()) {
                                failedCount.incrementAndGet();
                            } else {
                                processedCount.incrementAndGet();
                            }
                        });
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
    }

    public boolean submit(ReturnRequest request) {
        if (!running) {
            throw new IllegalStateException("Pipeline is shut down.");
        }
        return incomingQueue.offer(request);
    }

    public Future<ReturnRequest> submitAndTrack(ReturnRequest request) {
        CompletableFuture<ReturnRequest> future = new CompletableFuture<>();
        if (!running) {
            future.completeExceptionally(new IllegalStateException("Pipeline is shut down."));
            return future;
        }
        workerPool.submit(() -> {
            ReturnProcessor processor = new ReturnProcessor(request, stages);
            processor.run();
            if (request.isFailed()) {
                failedCount.incrementAndGet();
                future.completeExceptionally(
                        new RuntimeException(request.getFailureReason().orElse("Unknown failure"))
                );
            } else {
                processedCount.incrementAndGet();
                future.complete(request);
            }
        });
        return future;
    }

    public long getProcessedCount() { return processedCount.get(); }
    public long getFailedCount() { return failedCount.get(); }
    public int getQueueSize() { return incomingQueue.size(); }

    public void shutdown() throws InterruptedException {
        running = false;
        dispatcherExecutor.shutdown();
        dispatcherExecutor.awaitTermination(5, TimeUnit.SECONDS);
        workerPool.shutdown();
        workerPool.awaitTermination(10, TimeUnit.SECONDS);
    }

    @Override
    public void close() throws Exception {
        shutdown();
    }
}
