package smartlib.concurrent;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Thread-safe inventory manager for book copies.
 * Multiple threads may borrow and return copies concurrently.
 */
public class InventoryManager {

    private final Map<String, Integer> available = new HashMap<>();

    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private final Condition copyAvailable = lock.writeLock().newCondition();

    public void addBook(String isbn, int copies) {
        if (copies < 0) {
            throw new IllegalArgumentException("Copies cannot be negative");
        }

        lock.writeLock().lock();

        try {
            available.put(isbn, copies);
            copyAvailable.signalAll();
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Borrow one copy.
     * Blocks up to timeoutMs if no copy is available.
     */
    public boolean borrow(String isbn, long timeoutMs) throws InterruptedException {
        long nanos = TimeUnit.MILLISECONDS.toNanos(timeoutMs);

        lock.writeLock().lock();

        try {
            while (available.getOrDefault(isbn, 0) <= 0) {
                if (nanos <= 0L) {
                    return false;
                }

                nanos = copyAvailable.awaitNanos(nanos);
            }

            available.put(isbn, available.get(isbn) - 1);
            return true;

        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Return one copy and signal waiting borrowers.
     */
    public void returnCopy(String isbn) {
        lock.writeLock().lock();

        try {
            available.put(isbn, available.getOrDefault(isbn, 0) + 1);
            copyAvailable.signalAll();
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Read available count using read lock.
     */
    public int availableCopies(String isbn) {
        lock.readLock().lock();

        try {
            return available.getOrDefault(isbn, 0);
        } finally {
            lock.readLock().unlock();
        }
    }
}