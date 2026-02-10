package com.intuit.producerconsumer;

import java.time.Instant;

/**
 * Immutable value object representing an item transferred between producer and consumer.
 *
 * @author Niraj Malpani
 * @version 1.0
 */
public final class Item {

    private final int id;
    private final String data;
    private final Instant timestamp;

    /**
     * Constructs a new Item with auto-generated timestamp.
     *
     * @param id   unique identifier for this item
     * @param data the payload carried by this item
     */
    public Item(int id, String data) {
        if (id < 0) {
            throw new IllegalArgumentException("Item id must be non-negative, got: " + id);
        }
        if (data == null) {
            throw new NullPointerException("Item data must not be null");
        }
        this.id = id;
        this.data = data;
        this.timestamp = Instant.now();
    }

    public int getId() { return id; }

    public String getData() { return data; }

    public Instant getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return String.format("Item{id=%d, data='%s'}", id, data);
    }
}