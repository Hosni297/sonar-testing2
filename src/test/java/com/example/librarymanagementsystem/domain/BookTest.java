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


}

