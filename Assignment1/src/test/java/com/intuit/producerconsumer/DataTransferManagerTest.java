package com.intuit.producerconsumer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class DataTransferManagerTest {

    @Test
    @DisplayName("Test complete data transfer with verification")
    void testCompleteTransfer() throws InterruptedException {
        List<Item> items = List.of(
                new Item(1, "A"), new Item(2, "B"), new Item(3, "C"),
                new Item(4, "D"), new Item(5, "E")
        );

        DataTransferManager manager = new DataTransferManager(items, 3);
        manager.startTransfer();
        boolean completed = manager.waitForCompletion(10, TimeUnit.SECONDS);

        assertTrue(completed, "Transfer should complete within timeout");
        assertTrue(manager.verifyTransfer(), "All items should be transferred");
        assertEquals(5, manager.getTransferredItems().size());
    }

    @Test
    @DisplayName("Test transfer with single item")
    void testSingleItemTransfer() throws InterruptedException {
        List<Item> items = List.of(new Item(1, "only"));

        DataTransferManager manager = new DataTransferManager(items, 5);
        manager.startTransfer();
        boolean completed = manager.waitForCompletion(5, TimeUnit.SECONDS);

        assertTrue(completed);
        assertTrue(manager.verifyTransfer());
    }

    @Test
    @DisplayName("Test transfer preserves item order")
    void testTransferOrder() throws InterruptedException {
        List<Item> items = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            items.add(new Item(i, "Item-" + i));
        }

        DataTransferManager manager = new DataTransferManager(items, 3);
        manager.startTransfer();
        manager.waitForCompletion(15, TimeUnit.SECONDS);

        List<Item> transferred = manager.getTransferredItems();
        for (int i = 0; i < items.size(); i++) {
            assertEquals(items.get(i).getId(), transferred.get(i).getId());
        }
    }

    @Test
    @DisplayName("Test double start throws exception")
    void testDoubleStartThrowsException() {
        List<Item> items = List.of(new Item(1, "data"));
        DataTransferManager manager = new DataTransferManager(items, 5);
        manager.startTransfer();

        assertThrows(IllegalStateException.class, manager::startTransfer);
        manager.stopTransfer();
    }

    @Test
    @DisplayName("Test getQueueStatus returns status string")
    void testQueueStatus() {
        List<Item> items = List.of(new Item(1, "data"));
        DataTransferManager manager = new DataTransferManager(items, 5);

        String status = manager.getQueueStatus();
        assertNotNull(status);
        assertTrue(status.contains("Queue"));
    }

    @Test
    @DisplayName("Test stopTransfer terminates threads")
    void testStopTransfer() throws InterruptedException {
        List<Item> items = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            items.add(new Item(i, "data-" + i));
        }

        DataTransferManager manager = new DataTransferManager(items, 2);
        manager.startTransfer();
        Thread.sleep(200);
        manager.stopTransfer();

        // Transfer should not have completed all 100 items
        assertTrue(manager.getTransferredItems().size() < 100);
    }
}