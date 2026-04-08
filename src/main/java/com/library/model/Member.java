package com.library.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Member {

    public static final int MAX_BORROW_LIMIT = 3;

    private String memberId;
    private String name;
    private String email;
    private List<String> borrowedIsbns;

    public Member(String memberId, String name, String email) {
        if (memberId == null || memberId.isBlank()) throw new IllegalArgumentException("Member ID cannot be empty");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be empty");
        if (email == null || !email.contains("@")) throw new IllegalArgumentException("Invalid email address");

        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.borrowedIsbns = new ArrayList<>();
    }

    public boolean canBorrow() {
        return borrowedIsbns.size() < MAX_BORROW_LIMIT;
    }

    public void addBorrowedBook(String isbn) {
        if (!canBorrow()) {
            throw new IllegalStateException("Member has reached the borrow limit of " + MAX_BORROW_LIMIT);
        }
        borrowedIsbns.add(isbn);
    }

    public boolean returnBook(String isbn) {
        return borrowedIsbns.remove(isbn);
    }

    public boolean hasBorrowed(String isbn) {
        return borrowedIsbns.contains(isbn);
    }

    public int getBorrowedCount() {
        return borrowedIsbns.size();
    }

    // Getters
    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public List<String> getBorrowedIsbns() { return Collections.unmodifiableList(borrowedIsbns); }

    @Override
    public String toString() {
        return String.format("Member{id='%s', name='%s', borrowed=%d}", memberId, name, borrowedIsbns.size());
    }
}
