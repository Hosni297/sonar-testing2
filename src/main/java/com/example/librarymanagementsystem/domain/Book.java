package com.example.librarymanagementsystem.domain;

import java.util.Objects;

/**
 * Represents a book in the library.
 */
public class Book implements LibraryItem {   // ✅ صار يطبق الواجهة الجديدة

    private final String title;
    private final String author;
    private final String isbn;
    private boolean borrowed; // ✅ حالة الاستعارة

    public Book(String title, String author, String isbn) {
        this.title = Objects.requireNonNull(title);
        this.author = Objects.requireNonNull(author);
        this.isbn = Objects.requireNonNull(isbn);
        this.borrowed = false;
    }

    @Override
    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    // ✅ يظل موجود حتى الكود القديم اللي يستعمله ما ينكسر
    public String getIsbn() {
        return isbn;
    }

    // ✅ للواجهة الجديدة
    @Override
    public String getId() {
        return isbn;
    }

    @Override
    public boolean isBorrowed() {
        return borrowed;
    }

    @Override
    public void borrow() {
        if (borrowed) {
            throw new IllegalStateException("Book already borrowed");
        }
        borrowed = true;
    }

    @Override
    public void returnItem() {
        borrowed = false;
    }

    @Override
    public int getDueDays() {
        return 28; // الكتب تُستعار لمدة 28 يوم
    }

    @Override
    public String toString() {
        return "[" + isbn + "] " + title + " - " + author;
    }
}
