package smartlib.concurrent;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class InventoryManagerTest {

    @Test
    void borrowShouldReduceAvailableCopies() throws InterruptedException {
        InventoryManager inventory = new InventoryManager();

        inventory.addBook("ISBN001", 2);

        boolean borrowed = inventory.borrow("ISBN001", 1000);

        assertTrue(borrowed);
        assertEquals(1, inventory.availableCopies("ISBN001"));
    }

    @Test
    void borrowShouldTimeoutWhenNoCopyAvailable() throws InterruptedException {
        InventoryManager inventory = new InventoryManager();

        inventory.addBook("ISBN002", 0);

        boolean borrowed = inventory.borrow("ISBN002", 200);

        assertFalse(borrowed);
        assertEquals(0, inventory.availableCopies("ISBN002"));
    }

    @Test
    void returnCopyShouldIncreaseAvailableCopies() {
        InventoryManager inventory = new InventoryManager();

        inventory.addBook("ISBN003", 0);

        inventory.returnCopy("ISBN003");

        assertEquals(1, inventory.availableCopies("ISBN003"));
    }

    @Test
    void waitingBorrowerShouldWakeWhenCopyIsReturned() throws Exception {
        InventoryManager inventory = new InventoryManager();

        inventory.addBook("ISBN004", 0);

        ExecutorService executor = Executors.newSingleThreadExecutor();

        Future<Boolean> borrowResult = executor.submit(() ->
                inventory.borrow("ISBN004", 2000)
        );

        Thread.sleep(300);

        inventory.returnCopy("ISBN004");

        assertTrue(borrowResult.get());

        executor.shutdown();
    }

    @Test
    void shouldAvoidLostUpdatesUnderHighConcurrency() throws Exception {
        InventoryManager inventory = new InventoryManager();

        String isbn = "ISBN005";
        inventory.addBook(isbn, 100);

        ExecutorService executor = Executors.newFixedThreadPool(10);
        List<Callable<Boolean>> tasks = new ArrayList<>();

        for (int i = 0; i < 100; i++) {
            tasks.add(() -> inventory.borrow(isbn, 1000));
        }

        List<Future<Boolean>> results = executor.invokeAll(tasks);

        long successfulBorrows = results.stream()
                .filter(result -> {
                    try {
                        return result.get();
                    } catch (InterruptedException | ExecutionException e) {
                        return false;
                    }
                })
                .count();

        executor.shutdown();

        assertEquals(100, successfulBorrows);
        assertEquals(0, inventory.availableCopies(isbn));
    }
}