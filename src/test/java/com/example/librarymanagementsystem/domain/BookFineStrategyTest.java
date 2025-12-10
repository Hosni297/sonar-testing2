package com.example.librarymanagementsystem.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookFineStrategyTest {

    @Test
    void calculateFineShouldReturnZeroForZeroDays() {
        BookFineStrategy strategy = new BookFineStrategy();
        assertEquals(0.0, strategy.calculateFine(0));
    }

    @Test
    void calculateFineShouldReturn10PerDay() {
        BookFineStrategy strategy = new BookFineStrategy();
        
        assertEquals(10.0, strategy.calculateFine(1));
        assertEquals(20.0, strategy.calculateFine(2));
        assertEquals(30.0, strategy.calculateFine(3));
        assertEquals(100.0, strategy.calculateFine(10));
    }

    @Test
    void calculateFineShouldHandleLargeNumbers() {
        BookFineStrategy strategy = new BookFineStrategy();
        assertEquals(1000.0, strategy.calculateFine(100));
    }

    @Test
    void calculateFineShouldHandleNegativeDays() {
        BookFineStrategy strategy = new BookFineStrategy();
        // Strategy doesn't validate, just calculates
        assertEquals(-10.0, strategy.calculateFine(-1));
    }
}

