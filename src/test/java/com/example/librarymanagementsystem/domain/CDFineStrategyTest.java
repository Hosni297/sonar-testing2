package com.example.librarymanagementsystem.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CDFineStrategyTest {

    @Test
    void calculateFineShouldReturnZeroForZeroDays() {
        CDFineStrategy strategy = new CDFineStrategy();
        assertEquals(0.0, strategy.calculateFine(0));
    }

    @Test
    void calculateFineShouldReturn20PerDay() {
        CDFineStrategy strategy = new CDFineStrategy();
        
        assertEquals(20.0, strategy.calculateFine(1));
        assertEquals(40.0, strategy.calculateFine(2));
        assertEquals(60.0, strategy.calculateFine(3));
        assertEquals(200.0, strategy.calculateFine(10));
    }

    @Test
    void calculateFineShouldHandleLargeNumbers() {
        CDFineStrategy strategy = new CDFineStrategy();
        assertEquals(2000.0, strategy.calculateFine(100));
    }

    @Test
    void calculateFineShouldHandleNegativeDays() {
        CDFineStrategy strategy = new CDFineStrategy();
        // Strategy doesn't validate, just calculates
        assertEquals(-20.0, strategy.calculateFine(-1));
    }
}

