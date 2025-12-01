package com.example.librarymanagementsystem.domain;

/**
 * Fine calculation strategy for books.
 * Sprint 2 expects DAILY_FINE_RATE = 1.0
 */
public class BookFineStrategy implements FineStrategy {
    @Override
    public double calculateFine(int overdueDays) {
        return overdueDays * 10.0; // ✅ نفس القيمة القديمة
    }
}
