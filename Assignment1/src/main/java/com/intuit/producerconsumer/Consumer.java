package com.intuit.producerconsumer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Consumer thread that retrieves {@link Item} objects from a {@link SharedQueue}
 * and stores them in a destination container.
 *
 * <p>If the queue is empty, the consumer blocks until items become available.
 * Uses a timed dequeue to handle graceful shutdown if the producer terminates early.</p>
 *
 * @author Niraj Malpani
 * @version 1.0
 */
public class Consumer implements Runnable {

    private final SharedQueue sharedQueue;
    private final List<Item> destinationContainer;
    private final int expectedItemCount;
    private int itemsConsumed = 0;

    /**
     * Creates a new Consumer.
     *
     * @param sharedQueue       the shared blocking queue to consume from
     * @param expectedItemCount the number of items to consume before stopping
     */
    public Consumer(SharedQueue sharedQueue, int expectedItemCount) {
        this.sharedQueue = sharedQueue;
        this.expectedItemCount = expectedItemCount;
        this.destinationContainer = Collections.synchronizedList(new ArrayList<>());
    }

    @Override
    public void run() {
        System.out.printf("[CONSUMER] Starting — expecting %d items%n", expectedItemCount);
        try {
            for (int i = 0; i < expectedItemCount; i++) {
                Item item = sharedQueue.dequeue(5, TimeUnit.SECONDS);
                if (item == null) {
                    System.out.println("[CONSUMER] Timed out waiting for item — stopping");
                    break;
                }
                destinationContainer.add(item);
                itemsConsumed++;
                System.out.printf("[CONSUMER] Processed: %s (%d/%d)%n",
                        item, itemsConsumed, expectedItemCount);
                Thread.sleep(100); // Simulate processing latency
            }
            System.out.printf("[CONSUMER] Finished — %d items consumed%n", itemsConsumed);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.printf("[CONSUMER] Interrupted after consuming %d items%n", itemsConsumed);
        }
    }

    public List<Item> getConsumedItems() {
        return Collections.unmodifiableList(new ArrayList<>(destinationContainer));
    }

    public int getItemsConsumed() {
        return itemsConsumed;
    }
}