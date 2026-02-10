package com.intuit.producerconsumer;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Main application demonstrating the Producer-Consumer pattern with
 * thread synchronization and a bounded blocking queue.
 *
 * <p>This application showcases:</p>
 * <ul>
 *   <li>Custom blocking queue using ReentrantLock and Condition variables</li>
 *   <li>Thread coordination with wait/notify mechanism</li>
 *   <li>Concurrent data transfer between producer and consumer threads</li>
 *   <li>Graceful shutdown and transfer verification</li>
 * </ul>
 *
 * @author Niraj Malpani
 * @version 1.0
 */
public class ProducerConsumerApp {

    /** Queue capacity intentionally small to demonstrate blocking behavior */
    private static final int QUEUE_CAPACITY = 10;
    private static final int ITEM_COUNT = 15;

    public static void main(String[] args) {
        // Build source items
        List<Item> sourceItems = new ArrayList<>();
        for (int i = 1; i <= ITEM_COUNT; i++) {
            sourceItems.add(new Item(i, "Payload-" + i));
        }

        // Create manager and start transfer
        DataTransferManager manager = new DataTransferManager(sourceItems, QUEUE_CAPACITY);
        manager.startTransfer();

        // Periodically print queue status while transfer is running
        try {
            Thread.sleep(200);
            System.out.println("\n" + manager.getQueueStatus());

            // Wait for completion with timeout
            boolean completed = manager.waitForCompletion(30, TimeUnit.SECONDS);

            // Print results
            System.out.println("\n=== RESULTS ===");
            if (completed) {
                List<Item> transferred = manager.getTransferredItems();
                System.out.println("Source items:      " + sourceItems.size());
                System.out.println("Transferred items: " + transferred.size());

                System.out.println("\nTransferred contents:");
                transferred.forEach(item -> System.out.println("  " + item));

                System.out.println("\nTransfer verified: " + manager.verifyTransfer());
            } else {
                System.out.println("Transfer timed out — forcing shutdown");
                manager.stopTransfer();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Main thread interrupted");
            manager.stopTransfer();
        }
    }
}