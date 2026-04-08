package com.library.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MemberTest {

    private Member member;

    @BeforeEach
    void setUp() {
        member = new Member("M001", "Alice Johnson", "alice@example.com");
    }

    // ── Constructor validation ─────────────────────────────────────────────────

    @Test
    void constructor_validParams_createsMember() {
        assertEquals("M001", member.getMemberId());
        assertEquals("Alice Johnson", member.getName());
        assertEquals("alice@example.com", member.getEmail());
        assertEquals(0, member.getBorrowedCount());
    }

    @Test
    void constructor_nullMemberId_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Member(null, "Alice", "alice@example.com"));
    }

    @Test
    void constructor_blankName_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Member("M002", "  ", "alice@example.com"));
    }

    @Test
    void constructor_invalidEmail_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Member("M003", "Alice", "not-an-email"));
    }

    // ── canBorrow ─────────────────────────────────────────────────────────────

    @Test
    void canBorrow_whenNoBooksHeld_returnsTrue() {
        assertTrue(member.canBorrow());
    }

    @Test
    void canBorrow_whenAtLimit_returnsFalse() {
        member.addBorrowedBook("ISBN-001");
        member.addBorrowedBook("ISBN-002");
        member.addBorrowedBook("ISBN-003");
        assertFalse(member.canBorrow());
    }

    // ── addBorrowedBook ───────────────────────────────────────────────────────

    @Test
    void addBorrowedBook_incrementsBorrowedCount() {
        member.addBorrowedBook("ISBN-001");
        assertEquals(1, member.getBorrowedCount());
    }

    @Test
    void addBorrowedBook_exceedLimit_throwsException() {
        member.addBorrowedBook("ISBN-001");
        member.addBorrowedBook("ISBN-002");
        member.addBorrowedBook("ISBN-003");
        assertThrows(IllegalStateException.class, () -> member.addBorrowedBook("ISBN-004"));
    }

    // ── returnBook ────────────────────────────────────────────────────────────

    @Test
    void returnBook_borrowedBook_returnsTrueAndDecrementsCount() {
        member.addBorrowedBook("ISBN-001");
        boolean result = member.returnBook("ISBN-001");
        assertTrue(result);
        assertEquals(0, member.getBorrowedCount());
    }

    @Test
    void returnBook_notBorrowedBook_returnsFalse() {
        boolean result = member.returnBook("ISBN-999");
        assertFalse(result);
    }

    // ── hasBorrowed ───────────────────────────────────────────────────────────

    @Test
    void hasBorrowed_afterAdding_returnsTrue() {
        member.addBorrowedBook("ISBN-001");
        assertTrue(member.hasBorrowed("ISBN-001"));
    }

    @Test
    void hasBorrowed_notBorrowed_returnsFalse() {
        assertFalse(member.hasBorrowed("ISBN-999"));
    }

    // ── getBorrowedIsbns (immutability) ───────────────────────────────────────

    @Test
    void getBorrowedIsbns_returnsUnmodifiableList() {
        member.addBorrowedBook("ISBN-001");
        assertThrows(UnsupportedOperationException.class,
                () -> member.getBorrowedIsbns().add("ISBN-hacked"));
    }

    // ── toString ──────────────────────────────────────────────────────────────

    @Test
    void toString_containsMemberInfo() {
        String result = member.toString();
        assertTrue(result.contains("M001"));
        assertTrue(result.contains("Alice Johnson"));
    }
}
