package com.library.service;

import com.library.exception.BookNotFoundException;
import com.library.exception.MemberNotFoundException;
import com.library.model.Book;
import com.library.model.Member;

import java.util.*;

public class LibraryService {

    private final Map<String, Book> books = new HashMap<>();
    private final Map<String, Member> members = new HashMap<>();

    // ── Book management ──────────────────────────────────────────────────────

    public void addBook(Book book) {
        if (book == null) throw new IllegalArgumentException("Book cannot be null");
        books.put(book.getIsbn(), book);
    }

    public Book getBook(String isbn) {
        Book book = books.get(isbn);
        if (book == null) throw new BookNotFoundException(isbn);
        return book;
    }

    public List<Book> getAllBooks() {
        return new ArrayList<>(books.values());
    }

    public List<Book> searchByTitle(String keyword) {
        if (keyword == null || keyword.isBlank()) return new ArrayList<>();
        String lower = keyword.toLowerCase();
        List<Book> result = new ArrayList<>();
        for (Book b : books.values()) {
            if (b.getTitle().toLowerCase().contains(lower)) result.add(b);
        }
        return result;
    }

    public List<Book> searchByAuthor(String author) {
        if (author == null || author.isBlank()) return new ArrayList<>();
        String lower = author.toLowerCase();
        List<Book> result = new ArrayList<>();
        for (Book b : books.values()) {
            if (b.getAuthor().toLowerCase().contains(lower)) result.add(b);
        }
        return result;
    }

    // ── Member management ────────────────────────────────────────────────────

    public void registerMember(Member member) {
        if (member == null) throw new IllegalArgumentException("Member cannot be null");
        members.put(member.getMemberId(), member);
    }

    public Member getMember(String memberId) {
        Member member = members.get(memberId);
        if (member == null) throw new MemberNotFoundException(memberId);
        return member;
    }

    public List<Member> getAllMembers() {
        return new ArrayList<>(members.values());
    }

    // ── Borrow / Return ──────────────────────────────────────────────────────

    public void borrowBook(String memberId, String isbn) {
        Member member = getMember(memberId);
        Book book = getBook(isbn);

        if (!book.isAvailable()) {
            throw new IllegalStateException("Book '" + book.getTitle() + "' is not available");
        }
        if (!member.canBorrow()) {
            throw new IllegalStateException("Member has reached their borrow limit");
        }
        if (member.hasBorrowed(isbn)) {
            throw new IllegalStateException("Member already borrowed this book");
        }

        book.decrementAvailable();
        member.addBorrowedBook(isbn);
    }

    public void returnBook(String memberId, String isbn) {
        Member member = getMember(memberId);
        Book book = getBook(isbn);

        if (!member.hasBorrowed(isbn)) {
            throw new IllegalStateException("Member did not borrow this book");
        }

        member.returnBook(isbn);
        book.incrementAvailable();
    }

    public List<Book> getBorrowedBooks(String memberId) {
        Member member = getMember(memberId);
        List<Book> borrowed = new ArrayList<>();
        for (String isbn : member.getBorrowedIsbns()) {
            borrowed.add(getBook(isbn));
        }
        return borrowed;
    }

    // ── Statistics ───────────────────────────────────────────────────────────

    public int getTotalBooks() {
        return books.size();
    }

    public int getTotalMembers() {
        return members.size();
    }

    public long getAvailableBooksCount() {
        return books.values().stream().filter(Book::isAvailable).count();
    }
}
