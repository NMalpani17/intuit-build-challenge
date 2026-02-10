package com.intuit.producerconsumer;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Thread-safe bounded blocking queue for transferring {@link Item} objects
 * between producer and consumer threads.
 *
 * <p>Uses {@link ReentrantLock} with separate {@link Condition} variables
 * for full and empty states, avoiding unnecessary wake-ups.</p>
 *
 * @author Niraj Malpani
 * @version 1.0
 */
public class SharedQueue {

    private final Queue<Item> queue;
    private final int capacity;
    private final ReentrantLock lock;
    private final Condition notFull;
    private final Condition notEmpty;

    /**
     * Creates a SharedQueue with the specified maximum capacity.
     *
     * @param capacity the maximum number of items the queue can hold
     * @throws IllegalArgumentException if capacity is not positive
     */
    public SharedQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Queue capacity must be positive, got: " + capacity);
        }
        this.capacity = capacity;
        this.queue = new LinkedList<>();
        this.lock = new ReentrantLock();
        this.notFull = lock.newCondition();
        this.notEmpty = lock.newCondition();
    }

    /**
     * Adds an item to the queue, blocking if full.
     *
     * @param item the item to add
     * @throws InterruptedException if the thread is interrupted while waiting
     */
    public void enqueue(Item item) throws InterruptedException {
        lock.lock();
        try {
            while (queue.size() == capacity) {
                System.out.printf("[QUEUE] %s blocked — queue FULL (%d/%d)%n",
                        Thread.currentThread().getName(), queue.size(), capacity);
                notFull.await();
            }
            queue.offer(item);
            System.out.printf("[QUEUE] Enqueued: %s | Size: %d/%d%n", item, queue.size(), capacity);
            notEmpty.signal();
        } finally {
            lock.unlock();
        }
    }

    /**
     * Removes and returns the head item, blocking if empty.
     *
     * @return the head item
     * @throws InterruptedException if the thread is interrupted while waiting
     */
    public Item dequeue() throws InterruptedException {
        lock.lock();
        try {
            while (queue.isEmpty()) {
                System.out.printf("[QUEUE] %s blocked — queue EMPTY%n",
                        Thread.currentThread().getName());
                notEmpty.await();
            }
            Item item = queue.poll();
            System.out.printf("[QUEUE] Dequeued: %s | Size: %d/%d%n", item, queue.size(), capacity);
            notFull.signal();
            return item;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Removes and returns the head item, waiting up to the specified timeout.
     * Returns null if timeout expires — useful for graceful shutdown.
     *
     * @param timeout  the maximum time to wait
     * @param timeUnit the time unit of the timeout
     * @return the head item, or null if timeout expires
     * @throws InterruptedException if the thread is interrupted while waiting
     */
    public Item dequeue(long timeout, TimeUnit timeUnit) throws InterruptedException {
        lock.lock();
        try {
            while (queue.isEmpty()) {
                if (!notEmpty.await(timeout, timeUnit)) {
                    return null;
                }
            }
            Item item = queue.poll();
            notFull.signal();
            return item;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Returns a snapshot of the current queue status.
     *
     * @return formatted status string
     */
    public String getQueueStatus() {
        lock.lock();
        try {
            return String.format("Queue: [%d/%d]", queue.size(), capacity);
        } finally {
            lock.unlock();
        }
    }

    public int size() {
        lock.lock();
        try {
            return queue.size();
        } finally {
            lock.unlock();
        }
    }

    public int getCapacity() {
        return capacity;
    }

    public boolean isEmpty() {
        lock.lock();
        try {
            return queue.isEmpty();
        } finally {
            lock.unlock();
        }
    }

    public boolean isFull() {
        lock.lock();
        try {
            return queue.size() == capacity;
        } finally {
            lock.unlock();
        }
    }
}