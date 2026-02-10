package com.intuit.producerconsumer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProducerTest {

    @Test
    @DisplayName("Test producer enqueues all items")
    void testProducerEnqueuesAllItems() throws InterruptedException {
        List<Item> source = List.of(
                new Item(1, "A"), new Item(2, "B"), new Item(3, "C")
        );
        SharedQueue queue = new SharedQueue(10);

        Producer producer = new Producer(source, queue);
        Thread thread = new Thread(producer);
        thread.start();
        thread.join(5000);

        assertEquals(3, queue.size());
        assertEquals(3, producer.getItemsProduced());
    }

    @Test
    @DisplayName("Test producer with empty source")
    void testProducerWithEmptySource() throws InterruptedException {
        List<Item> source = new ArrayList<>();
        SharedQueue queue = new SharedQueue(5);

        Producer producer = new Producer(source, queue);
        Thread thread = new Thread(producer);
        thread.start();
        thread.join(2000);

        assertEquals(0, queue.size());
        assertEquals(0, producer.getItemsProduced());
    }

    @Test
    @DisplayName("Test producer blocks when queue is full")
    void testProducerBlocksOnFullQueue() throws InterruptedException {
        List<Item> source = List.of(
                new Item(1, "A"), new Item(2, "B"), new Item(3, "C"),
                new Item(4, "D"), new Item(5, "E")
        );
        SharedQueue queue = new SharedQueue(2);

        Producer producer = new Producer(source, queue);
        Thread thread = new Thread(producer);
        thread.start();

        Thread.sleep(300); // Let producer fill queue and block

        // Producer should be blocked — not all items produced yet
        assertTrue(producer.getItemsProduced() < 5, "Producer should block when queue is full");

        // Drain queue to unblock producer
        for (int i = 0; i < 5; i++) {
            queue.dequeue();
        }

        thread.join(5000);
        assertEquals(5, producer.getItemsProduced());
    }
}