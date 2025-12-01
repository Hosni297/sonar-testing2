package com.example.librarymanagementsystem.domain;

/**
 * Fine calculation strategy for CDs.
 * Sprint 2 expects a slightly different rate, e.g. 2.0
 */
public class CDFineStrategy implements FineStrategy {
    @Override
    public double calculateFine(int overdueDays) {
        return overdueDays * 20.0; // ✅ فرق بسيط للـ CD
    }
}
