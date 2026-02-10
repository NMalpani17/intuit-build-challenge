package com.intuit.producerconsumer;

import java.util.List;

/**
 * Producer thread that reads {@link Item} objects from a source container
 * and places them into a {@link SharedQueue}.
 *
 * <p>If the queue is full, the producer blocks until space becomes available.</p>
 *
 * @author Niraj Malpani
 * @version 1.0
 */
public class Producer implements Runnable {

    private final List<Item> sourceContainer;
    private final SharedQueue sharedQueue;
    private int itemsProduced = 0;

    /**
     * Creates a new Producer.
     *
     * @param sourceContainer the list of items to produce
     * @param sharedQueue     the shared blocking queue
     */
    public Producer(List<Item> sourceContainer, SharedQueue sharedQueue) {
        this.sourceContainer = sourceContainer;
        this.sharedQueue = sharedQueue;
    }

    @Override
    public void run() {
        System.out.printf("[PRODUCER] Starting — %d items to produce%n", sourceContainer.size());
        try {
            for (Item item : sourceContainer) {
                sharedQueue.enqueue(item);
                itemsProduced++;
                Thread.sleep(50); // Simulate production latency
            }
            System.out.printf("[PRODUCER] Finished — %d items produced%n", itemsProduced);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.printf("[PRODUCER] Interrupted after producing %d items%n", itemsProduced);
        }
    }

    public int getItemsProduced() {
        return itemsProduced;
    }
}