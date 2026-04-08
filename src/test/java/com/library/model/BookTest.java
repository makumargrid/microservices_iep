package com.library.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class BookTest {

    // ── Constructor validation ────────────────────────────────────────────────

    @Test
    void constructor_validParams_createsBook() {
        Book book = new Book("978-0-13-468599-1", "Clean Code", "Robert C. Martin", 5);

        assertEquals("978-0-13-468599-1", book.getIsbn());
        assertEquals("Clean Code", book.getTitle());
        assertEquals("Robert C. Martin", book.getAuthor());
        assertEquals(5, book.getTotalCopies());
        assertEquals(5, book.getAvailableCopies());
    }

    @Test
    void constructor_nullIsbn_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Book(null, "Clean Code", "Author", 1));
    }

    @Test
    void constructor_blankIsbn_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Book("   ", "Clean Code", "Author", 1));
    }

    @Test
    void constructor_nullTitle_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Book("ISBN-001", null, "Author", 1));
    }

    @Test
    void constructor_nullAuthor_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Book("ISBN-001", "Title", null, 1));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -100})
    void constructor_nonPositiveCopies_throwsException(int copies) {
        assertThrows(IllegalArgumentException.class,
                () -> new Book("ISBN-001", "Title", "Author", copies));
    }

    // ── isAvailable ───────────────────────────────────────────────────────────

    @Test
    void isAvailable_whenCopiesExist_returnsTrue() {
        Book book = new Book("ISBN-001", "Title", "Author", 2);
        assertTrue(book.isAvailable());
    }

    @Test
    void isAvailable_whenNoCopiesLeft_returnsFalse() {
        Book book = new Book("ISBN-001", "Title", "Author", 1);
        book.decrementAvailable();
        assertFalse(book.isAvailable());
    }

    // ── decrementAvailable ────────────────────────────────────────────────────

    @Test
    void decrementAvailable_reducesCountByOne() {
        Book book = new Book("ISBN-001", "Title", "Author", 3);
        book.decrementAvailable();
        assertEquals(2, book.getAvailableCopies());
    }

    @Test
    void decrementAvailable_whenNoCopies_throwsException() {
        Book book = new Book("ISBN-001", "Title", "Author", 1);
        book.decrementAvailable();
        assertThrows(IllegalStateException.class, book::decrementAvailable);
    }

    // ── incrementAvailable ────────────────────────────────────────────────────

    @Test
    void incrementAvailable_increasesCountByOne() {
        Book book = new Book("ISBN-001", "Title", "Author", 2);
        book.decrementAvailable();
        book.incrementAvailable();
        assertEquals(2, book.getAvailableCopies());
    }

    @Test
    void incrementAvailable_whenAllCopiesReturned_throwsException() {
        Book book = new Book("ISBN-001", "Title", "Author", 2);
        assertThrows(IllegalStateException.class, book::incrementAvailable);
    }

    // ── toString ──────────────────────────────────────────────────────────────

    @Test
    void toString_containsRelevantInfo() {
        Book book = new Book("ISBN-001", "Clean Code", "Robert", 3);
        String result = book.toString();
        assertTrue(result.contains("ISBN-001"));
        assertTrue(result.contains("Clean Code"));
    }
}
