package com.library.model;

public class Book {

    private String isbn;
    private String title;
    private String author;
    private int totalCopies;
    private int availableCopies;

    public Book(String isbn, String title, String author, int totalCopies) {
        if (isbn == null || isbn.isBlank()) throw new IllegalArgumentException("ISBN cannot be empty");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Title cannot be empty");
        if (author == null || author.isBlank()) throw new IllegalArgumentException("Author cannot be empty");
        if (totalCopies <= 0) throw new IllegalArgumentException("Total copies must be positive");

        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    public void decrementAvailable() {
        if (availableCopies == 0) throw new IllegalStateException("No copies available to borrow");
        availableCopies--;
    }

    public void incrementAvailable() {
        if (availableCopies >= totalCopies) throw new IllegalStateException("All copies already returned");
        availableCopies++;
    }

    // Getters
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }

    @Override
    public String toString() {
        return String.format("Book{isbn='%s', title='%s', author='%s', available=%d/%d}",
                isbn, title, author, availableCopies, totalCopies);
    }
}
