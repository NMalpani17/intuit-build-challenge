package com.intuit.producerconsumer;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Orchestrates the producer-consumer data transfer lifecycle.
 *
 * <p>Manages thread creation, startup, monitoring, and graceful shutdown.</p>
 *
 * @author Niraj Malpani
 * @version 1.0
 */
public class DataTransferManager {

    private final List<Item> sourceItems;
    private final SharedQueue sharedQueue;
    private final Producer producer;
    private final Consumer consumer;
    private Thread producerThread;
    private Thread consumerThread;
    private boolean transferStarted = false;

    /**
     * Creates a DataTransferManager with the specified items and queue capacity.
     *
     * @param sourceItems   the items to transfer
     * @param queueCapacity the bounded capacity of the shared queue
     */
    public DataTransferManager(List<Item> sourceItems, int queueCapacity) {
        this.sourceItems = sourceItems;
        this.sharedQueue = new SharedQueue(queueCapacity);
        this.producer = new Producer(sourceItems, sharedQueue);
        this.consumer = new Consumer(sharedQueue, sourceItems.size());
    }

    /**
     * Starts the data transfer by launching producer and consumer threads.
     *
     * @throws IllegalStateException if transfer has already been started
     */
    public void startTransfer() {
        if (transferStarted) {
            throw new IllegalStateException("Transfer already started");
        }
        transferStarted = true;

        System.out.println("=== DATA TRANSFER STARTED ===");
        System.out.printf("Items: %d | Queue capacity: %d%n%n", sourceItems.size(), sharedQueue.getCapacity());

        producerThread = new Thread(producer, "Producer-Thread");
        consumerThread = new Thread(consumer, "Consumer-Thread");
        producerThread.start();
        consumerThread.start();
    }

    /**
     * Forces both threads to stop via interruption.
     */
    public void stopTransfer() {
        System.out.println("\n[MANAGER] Stopping transfer...");
        if (producerThread != null) producerThread.interrupt();
        if (consumerThread != null) consumerThread.interrupt();

        try {
            if (producerThread != null) producerThread.join(2000);
            if (consumerThread != null) consumerThread.join(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("[MANAGER] Transfer stopped");
    }

    /**
     * Blocks until both threads finish or the timeout expires.
     *
     * @param timeout  maximum time to wait
     * @param timeUnit the time unit
     * @return true if both threads completed within timeout
     * @throws InterruptedException if the calling thread is interrupted
     */
    public boolean waitForCompletion(long timeout, TimeUnit timeUnit) throws InterruptedException {
        long deadlineMs = System.currentTimeMillis() + timeUnit.toMillis(timeout);

        if (producerThread != null) {
            long remaining = deadlineMs - System.currentTimeMillis();
            if (remaining > 0) producerThread.join(remaining);
        }
        if (consumerThread != null) {
            long remaining = deadlineMs - System.currentTimeMillis();
            if (remaining > 0) consumerThread.join(remaining);
        }

        boolean done = (producerThread == null || !producerThread.isAlive())
                && (consumerThread == null || !consumerThread.isAlive());
        return done;
    }

    /** Returns current queue status. */
    public String getQueueStatus() {
        return sharedQueue.getQueueStatus();
    }

    /** Returns the items successfully transferred to the consumer. */
    public List<Item> getTransferredItems() {
        return consumer.getConsumedItems();
    }

    /** Verifies all source items were received by the consumer. */
    public boolean verifyTransfer() {
        List<Item> transferred = getTransferredItems();
        return transferred.size() == sourceItems.size();
    }
}