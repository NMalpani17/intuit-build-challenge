package com.intuit.producerconsumer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConsumerTest {

    @Test
    @DisplayName("Test consumer retrieves all items")
    void testConsumerRetrievesAllItems() throws InterruptedException {
        SharedQueue queue = new SharedQueue(5);
        queue.enqueue(new Item(1, "X"));
        queue.enqueue(new Item(2, "Y"));
        queue.enqueue(new Item(3, "Z"));

        Consumer consumer = new Consumer(queue, 3);
        Thread thread = new Thread(consumer);
        thread.start();
        thread.join(5000);

        assertEquals(3, consumer.getItemsConsumed());
        assertEquals(3, consumer.getConsumedItems().size());
    }

    @Test
    @DisplayName("Test consumer maintains FIFO order")
    void testConsumerMaintainsOrder() throws InterruptedException {
        SharedQueue queue = new SharedQueue(5);
        queue.enqueue(new Item(1, "First"));
        queue.enqueue(new Item(2, "Second"));
        queue.enqueue(new Item(3, "Third"));

        Consumer consumer = new Consumer(queue, 3);
        Thread thread = new Thread(consumer);
        thread.start();
        thread.join(5000);

        List<Item> consumed = consumer.getConsumedItems();
        assertEquals("First", consumed.get(0).getData());
        assertEquals("Second", consumed.get(1).getData());
        assertEquals("Third", consumed.get(2).getData());
    }

    @Test
    @DisplayName("Test consumer with zero expected items")
    void testConsumerWithZeroItems() throws InterruptedException {
        SharedQueue queue = new SharedQueue(5);
        Consumer consumer = new Consumer(queue, 0);
        Thread thread = new Thread(consumer);
        thread.start();
        thread.join(2000);

        assertEquals(0, consumer.getItemsConsumed());
    }

    @Test
    @DisplayName("Test consumer times out on empty queue")
    void testConsumerTimesOut() throws InterruptedException {
        SharedQueue queue = new SharedQueue(5);
        Consumer consumer = new Consumer(queue, 3); // Expects 3 but none available
        Thread thread = new Thread(consumer);
        thread.start();
        thread.join(10000);

        assertTrue(consumer.getItemsConsumed() < 3, "Consumer should stop after timeout");
    }
}