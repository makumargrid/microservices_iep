package com.library.service;

import com.library.exception.BookNotFoundException;
import com.library.exception.MemberNotFoundException;
import com.library.model.Book;
import com.library.model.Member;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LibraryServiceTest {

    private LibraryService service;

    private Book cleanCode;
    private Book effectiveJava;
    private Book designPatterns;
    private Member alice;
    private Member bob;

    @BeforeEach
    void setUp() {
        service = new LibraryService();

        cleanCode     = new Book("ISBN-001", "Clean Code", "Robert C. Martin", 2);
        effectiveJava = new Book("ISBN-002", "Effective Java", "Joshua Bloch", 1);
        designPatterns= new Book("ISBN-003", "Design Patterns", "Gang of Four", 3);

        alice = new Member("M001", "Alice", "alice@example.com");
        bob   = new Member("M002", "Bob",   "bob@example.com");

        service.addBook(cleanCode);
        service.addBook(effectiveJava);
        service.addBook(designPatterns);

        service.registerMember(alice);
        service.registerMember(bob);
    }

    // ── addBook / getBook ─────────────────────────────────────────────────────

    @Test
    void addBook_null_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> service.addBook(null));
    }

    @Test
    void getBook_existingIsbn_returnsBook() {
        Book book = service.getBook("ISBN-001");
        assertEquals("Clean Code", book.getTitle());
    }

    @Test
    void getBook_unknownIsbn_throwsBookNotFoundException() {
        assertThrows(BookNotFoundException.class, () -> service.getBook("UNKNOWN"));
    }

    @Test
    void getAllBooks_returnsAllAddedBooks() {
        List<Book> all = service.getAllBooks();
        assertEquals(3, all.size());
    }

    // ── searchByTitle ─────────────────────────────────────────────────────────

    @Test
    void searchByTitle_matchingKeyword_returnsResults() {
        List<Book> results = service.searchByTitle("code");
        assertEquals(1, results.size());
        assertEquals("Clean Code", results.get(0).getTitle());
    }

    @Test
    void searchByTitle_caseInsensitive_returnsResults() {
        List<Book> results = service.searchByTitle("CLEAN");
        assertFalse(results.isEmpty());
    }

    @Test
    void searchByTitle_noMatch_returnsEmptyList() {
        List<Book> results = service.searchByTitle("XYZ-NoMatch");
        assertTrue(results.isEmpty());
    }

    @Test
    void searchByTitle_blankKeyword_returnsEmptyList() {
        List<Book> results = service.searchByTitle("   ");
        assertTrue(results.isEmpty());
    }

    @Test
    void searchByTitle_nullKeyword_returnsEmptyList() {
        List<Book> results = service.searchByTitle(null);
        assertTrue(results.isEmpty());
    }

    // ── searchByAuthor ────────────────────────────────────────────────────────

    @Test
    void searchByAuthor_matchingName_returnsResults() {
        List<Book> results = service.searchByAuthor("Joshua");
        assertEquals(1, results.size());
        assertEquals("Effective Java", results.get(0).getTitle());
    }

    @Test
    void searchByAuthor_noMatch_returnsEmptyList() {
        assertTrue(service.searchByAuthor("Unknown Author").isEmpty());
    }

    // ── registerMember / getMember ────────────────────────────────────────────

    @Test
    void registerMember_null_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> service.registerMember(null));
    }

    @Test
    void getMember_existingId_returnsMember() {
        Member m = service.getMember("M001");
        assertEquals("Alice", m.getName());
    }

    @Test
    void getMember_unknownId_throwsMemberNotFoundException() {
        assertThrows(MemberNotFoundException.class, () -> service.getMember("GHOST"));
    }

    @Test
    void getAllMembers_returnsAllRegisteredMembers() {
        assertEquals(2, service.getAllMembers().size());
    }

    // ── borrowBook ────────────────────────────────────────────────────────────

    @Test
    void borrowBook_success_decreasesAvailableCopies() {
        service.borrowBook("M001", "ISBN-001");
        assertEquals(1, cleanCode.getAvailableCopies());
    }

    @Test
    void borrowBook_success_memberHasBorrowedBook() {
        service.borrowBook("M001", "ISBN-001");
        assertTrue(alice.hasBorrowed("ISBN-001"));
    }

    @Test
    void borrowBook_unavailableBook_throwsException() {
        service.borrowBook("M001", "ISBN-002"); // Only 1 copy
        assertThrows(IllegalStateException.class,
                () -> service.borrowBook("M002", "ISBN-002"));
    }

    @Test
    void borrowBook_memberAlreadyBorrowedSameBook_throwsException() {
        service.borrowBook("M001", "ISBN-001");
        assertThrows(IllegalStateException.class,
                () -> service.borrowBook("M001", "ISBN-001"));
    }

    @Test
    void borrowBook_memberAtBorrowLimit_throwsException() {
        service.borrowBook("M001", "ISBN-001");
        service.borrowBook("M001", "ISBN-002");
        service.borrowBook("M001", "ISBN-003");
        Book extra = new Book("ISBN-004", "Refactoring", "Martin Fowler", 1);
        service.addBook(extra);
        assertThrows(IllegalStateException.class,
                () -> service.borrowBook("M001", "ISBN-004"));
    }

    @Test
    void borrowBook_unknownMember_throwsException() {
        assertThrows(MemberNotFoundException.class,
                () -> service.borrowBook("GHOST", "ISBN-001"));
    }

    @Test
    void borrowBook_unknownBook_throwsException() {
        assertThrows(BookNotFoundException.class,
                () -> service.borrowBook("M001", "UNKNOWN"));
    }

    // ── returnBook ────────────────────────────────────────────────────────────

    @Test
    void returnBook_success_increasesAvailableCopies() {
        service.borrowBook("M001", "ISBN-001");
        service.returnBook("M001", "ISBN-001");
        assertEquals(2, cleanCode.getAvailableCopies());
    }

    @Test
    void returnBook_success_memberNoLongerHasBook() {
        service.borrowBook("M001", "ISBN-001");
        service.returnBook("M001", "ISBN-001");
        assertFalse(alice.hasBorrowed("ISBN-001"));
    }

    @Test
    void returnBook_notBorrowed_throwsException() {
        assertThrows(IllegalStateException.class,
                () -> service.returnBook("M001", "ISBN-001"));
    }

    @Test
    void returnBook_unknownMember_throwsException() {
        assertThrows(MemberNotFoundException.class,
                () -> service.returnBook("GHOST", "ISBN-001"));
    }

    @Test
    void returnBook_unknownBook_throwsException() {
        assertThrows(BookNotFoundException.class,
                () -> service.returnBook("M001", "UNKNOWN"));
    }

    // ── getBorrowedBooks ──────────────────────────────────────────────────────

    @Test
    void getBorrowedBooks_afterBorrowing_returnsCorrectBooks() {
        service.borrowBook("M001", "ISBN-001");
        service.borrowBook("M001", "ISBN-003");
        List<Book> borrowed = service.getBorrowedBooks("M001");
        assertEquals(2, borrowed.size());
    }

    @Test
    void getBorrowedBooks_noBooksHeld_returnsEmptyList() {
        assertTrue(service.getBorrowedBooks("M001").isEmpty());
    }

    // ── Statistics ────────────────────────────────────────────────────────────

    @Test
    void getTotalBooks_returnsCorrectCount() {
        assertEquals(3, service.getTotalBooks());
    }

    @Test
    void getTotalMembers_returnsCorrectCount() {
        assertEquals(2, service.getTotalMembers());
    }

    @Test
    void getAvailableBooksCount_afterBorrowing_decreases() {
        service.borrowBook("M001", "ISBN-002"); // Last copy of effectiveJava
        long available = service.getAvailableBooksCount();
        assertEquals(2, available); // cleanCode and designPatterns still available
    }
}
