package com.example.librarymanagementsystem.domain;



import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookTest {

    @Test
    void constructorAndGettersShouldWork() {
        Book book = new Book("Clean Code", "Robert C. Martin", "9780132350884");

        assertEquals("Clean Code", book.getTitle());
        assertEquals("Robert C. Martin", book.getAuthor());
        assertEquals("9780132350884", book.getIsbn());
    }

    @Test
    void toStringShouldContainIsbnTitleAndAuthor() {
        Book book = new Book("Clean Code", "Robert C. Martin", "9780132350884");
        String s = book.toString();

        assertTrue(s.contains("9780132350884"));
        assertTrue(s.contains("Clean Code"));
        assertTrue(s.contains("Robert C. Martin"));
    }

    @Test
    void constructorShouldThrowIfTitleIsNull() {
        assertThrows(NullPointerException.class,
                () -> new Book(null, "Author", "ISBN"));
    }

    @Test
    void constructorShouldThrowIfAuthorIsNull() {
        assertThrows(NullPointerException.class,
                () -> new Book("Title", null, "ISBN"));
    }

    @Test
    void constructorShouldThrowIfIsbnIsNull() {
        assertThrows(NullPointerException.class,
                () -> new Book("Title", "Author", null));
    }

    @Test
    void getIdShouldReturnIsbn() {
        Book book = new Book("Clean Code", "Robert C. Martin", "9780132350884");
        assertEquals("9780132350884", book.getId());
    }

    @Test
    void isBorrowedShouldReturnFalseInitially() {
        Book book = new Book("Clean Code", "Robert C. Martin", "9780132350884");
        assertFalse(book.isBorrowed());
    }

    @Test
    void borrowShouldSetBorrowedToTrue() {
        Book book = new Book("Clean Code", "Robert C. Martin", "9780132350884");
        assertFalse(book.isBorrowed());
        
        book.borrow();
        assertTrue(book.isBorrowed());
    }

    @Test
    void borrowShouldThrowIfAlreadyBorrowed() {
        Book book = new Book("Clean Code", "Robert C. Martin", "9780132350884");
        book.borrow();
        
        assertThrows(IllegalStateException.class,
                () -> book.borrow(),
                "Should not allow borrowing already borrowed book");
    }

    @Test
    void returnItemShouldSetBorrowedToFalse() {
        Book book = new Book("Clean Code", "Robert C. Martin", "9780132350884");
        book.borrow();
        assertTrue(book.isBorrowed());
        
        book.returnItem();
        assertFalse(book.isBorrowed());
    }

    @Test
    void returnItemCanBeCalledMultipleTimes() {
        Book book = new Book("Clean Code", "Robert C. Martin", "9780132350884");
        book.returnItem();
        book.returnItem(); // Should not throw
        assertFalse(book.isBorrowed());
    }

    @Test
    void getDueDaysShouldReturn28() {
        Book book = new Book("Clean Code", "Robert C. Martin", "9780132350884");
        assertEquals(28, book.getDueDays());
    }
}

