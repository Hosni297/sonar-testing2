package com.example.librarymanagementsystem.domain;


import java.util.Objects;

/**
 * Represents a book in the library.
 */
public class Book {

    private final String title;
    private final String author;
    private final String isbn;

    public Book(String title, String author, String isbn) {
        this.title = Objects.requireNonNull(title);
        this.author = Objects.requireNonNull(author);
        this.isbn = Objects.requireNonNull(isbn);
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    @Override
    public String toString() {
        return "[" + isbn + "] " + title + " - " + author;
    }
}
