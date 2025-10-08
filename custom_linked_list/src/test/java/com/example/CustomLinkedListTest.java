package com.example;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CustomLinkedListTest {
    private CustomLinkedList<String> list;

    @BeforeEach
    public void setUp(){
        list = new CustomLinkedList<>();
    }

    @Test
    public void testAddFirstAndGetFirst() {
        list.addFirst("A");
        assertEquals(1, list.size());
        assertEquals("A", list.getFirst());

        list.addFirst("B");
        assertEquals(2, list.size());
        assertEquals("B", list.getFirst());
    }

    @Test
    public void testAddLastAndGetLast() {
        list.addLast("A");
        assertEquals(1, list.size());
        assertEquals("A", list.getLast());

        list.addLast("B");
        assertEquals(2, list.size());
        assertEquals("B", list.getLast());
    }

    @Test
    public void testGetByIndex() {
        list.addLast("A");
        list.addLast("B");
        list.addLast("C");

        assertEquals("A", list.get(0));
        assertEquals("B", list.get(1));
        assertEquals("C", list.get(2));
    }

    @Test
    public void testAddByIndex() {
        list.addLast("A");
        list.addLast("C");
        list.add(1, "B");

        assertEquals(3, list.size());
        assertEquals("A", list.get(0));
        assertEquals("B", list.get(1));
        assertEquals("C", list.get(2));
    }

    @Test
    public void testRemoveFirst() {
        list.addLast("A");
        list.addLast("B");
        String removed = list.removeFirst();
        assertEquals("A", removed);
        assertEquals(1, list.size());
        assertEquals("B", list.getFirst());
    }

    @Test
    public void testRemoveLast() {
        list.addLast("A");
        list.addLast("B");
        String removed = list.removeLast();
        assertEquals("B", removed);
        assertEquals(1, list.size());
        assertEquals("A", list.getLast());
    }

    @Test
    public void testRemoveByIndex() {
        list.addLast("A");
        list.addLast("B");
        list.addLast("C");
        String removed = list.remove(1);
        assertEquals("B", removed);
        assertEquals(2, list.size());
        assertEquals("A", list.get(0));
        assertEquals("C", list.get(1));
    }

    @Test
    public void testSize() {
        assertEquals(0, list.size());
        list.addFirst("A");
        assertEquals(1, list.size());
        list.addLast("B");
        assertEquals(2, list.size());
        list.removeFirst();
        assertEquals(1, list.size());
        list.removeLast();
        assertEquals(0, list.size());
    }

    @Test
    public void testExceptions() {
        assertThrows(IllegalStateException.class, () -> list.getFirst());
        assertThrows(IllegalStateException.class, () -> list.getLast());
        assertThrows(IllegalStateException.class, () -> list.removeFirst());
        assertThrows(IllegalStateException.class, () -> list.removeLast());
        assertThrows(IllegalStateException.class, () -> list.get(0));
        assertThrows(IllegalStateException.class, () -> list.remove(0));
        list.addLast("A");
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.add(2, "B"));
    }
}
