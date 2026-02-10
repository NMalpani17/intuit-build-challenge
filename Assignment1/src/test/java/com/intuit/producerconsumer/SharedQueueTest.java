package com.intuit.producerconsumer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class SharedQueueTest {

    private SharedQueue queue;

    @BeforeEach
    void setUp() {
        queue = new SharedQueue(3);
    }

    @Test
    @DisplayName("Test basic enqueue and dequeue")
    void testBasicEnqueueDequeue() throws InterruptedException {
        Item item1 = new Item(1, "first");
        Item item2 = new Item(2, "second");

        queue.enqueue(item1);
        queue.enqueue(item2);

        assertEquals(item1, queue.dequeue());
        assertEquals(item2, queue.dequeue());
    }

    @Test
    @DisplayName("Test FIFO ordering is maintained")
    void testFIFOOrdering() throws InterruptedException {
        queue.enqueue(new Item(1, "A"));
        queue.enqueue(new Item(2, "B"));
        queue.enqueue(new Item(3, "C"));

        assertEquals("A", queue.dequeue().getData());
        assertEquals("B", queue.dequeue().getData());
        assertEquals("C", queue.dequeue().getData());
    }

    @Test
    @DisplayName("Test queue capacity enforcement")
    void testCapacityEnforcement() throws InterruptedException {
        queue.enqueue(new Item(1, "a"));
        queue.enqueue(new Item(2, "b"));
        queue.enqueue(new Item(3, "c"));

        assertEquals(3, queue.size());
        assertTrue(queue.isFull());
    }

    @Test
    @DisplayName("Test blocking when queue is full")
    void testBlockingOnFullQueue() throws InterruptedException {
        queue.enqueue(new Item(1, "a"));
        queue.enqueue(new Item(2, "b"));
        queue.enqueue(new Item(3, "c"));

        AtomicBoolean enqueued = new AtomicBoolean(false);
        CountDownLatch started = new CountDownLatch(1);

        Thread producer = new Thread(() -> {
            try {
                started.countDown();
                queue.enqueue(new Item(4, "d")); // Should block
                enqueued.set(true);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        producer.start();
        started.await();
        Thread.sleep(100);

        assertFalse(enqueued.get(), "Producer should be blocked on full queue");

        queue.dequeue(); // Free space
        producer.join(1000);

        assertTrue(enqueued.get(), "Producer should complete after space freed");
    }

    @Test
    @DisplayName("Test blocking when queue is empty")
    void testBlockingOnEmptyQueue() throws InterruptedException {
        AtomicBoolean dequeued = new AtomicBoolean(false);
        CountDownLatch started = new CountDownLatch(1);

        Thread consumer = new Thread(() -> {
            try {
                started.countDown();
                queue.dequeue(); // Should block
                dequeued.set(true);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        consumer.start();
        started.await();
        Thread.sleep(100);

        assertFalse(dequeued.get(), "Consumer should be blocked on empty queue");

        queue.enqueue(new Item(1, "data")); // Provide item
        consumer.join(1000);

        assertTrue(dequeued.get(), "Consumer should complete after item available");
    }

    @Test
    @DisplayName("Test timed dequeue returns null on timeout")
    void testTimedDequeueTimeout() throws InterruptedException {
        Item result = queue.dequeue(200, TimeUnit.MILLISECONDS);
        assertNull(result, "Timed dequeue should return null on empty queue");
    }

    @Test
    @DisplayName("Test timed dequeue returns item when available")
    void testTimedDequeueSuccess() throws InterruptedException {
        queue.enqueue(new Item(1, "data"));
        Item result = queue.dequeue(1, TimeUnit.SECONDS);
        assertNotNull(result);
        assertEquals("data", result.getData());
    }

    @Test
    @DisplayName("Test invalid capacity throws exception")
    void testInvalidCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new SharedQueue(0));
        assertThrows(IllegalArgumentException.class, () -> new SharedQueue(-5));
    }

    @Test
    @DisplayName("Test getQueueStatus returns formatted string")
    void testGetQueueStatus() throws InterruptedException {
        queue.enqueue(new Item(1, "a"));
        String status = queue.getQueueStatus();
        assertTrue(status.contains("1/3"));
    }

    @Test
    @DisplayName("Test isEmpty and isFull states")
    void testEmptyAndFullStates() throws InterruptedException {
        assertTrue(queue.isEmpty());
        assertFalse(queue.isFull());

        queue.enqueue(new Item(1, "a"));
        queue.enqueue(new Item(2, "b"));
        queue.enqueue(new Item(3, "c"));

        assertFalse(queue.isEmpty());
        assertTrue(queue.isFull());
    }
}