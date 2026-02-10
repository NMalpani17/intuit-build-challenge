package com.intuit.producerconsumer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ItemTest {

    @Test
    @DisplayName("Test item creation with valid data")
    void testValidItemCreation() {
        Item item = new Item(1, "test-data");
        assertEquals(1, item.getId());
        assertEquals("test-data", item.getData());
        assertNotNull(item.getTimestamp());
    }

    @Test
    @DisplayName("Test item rejects negative id")
    void testNegativeIdThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Item(-1, "data"));
    }

    @Test
    @DisplayName("Test item rejects null data")
    void testNullDataThrowsException() {
        assertThrows(NullPointerException.class, () -> new Item(1, null));
    }

    @Test
    @DisplayName("Test item toString format")
    void testToString() {
        Item item = new Item(5, "payload");
        String str = item.toString();
        assertTrue(str.contains("id=5"));
        assertTrue(str.contains("data='payload'"));
    }
}