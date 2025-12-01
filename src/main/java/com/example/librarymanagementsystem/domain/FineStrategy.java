package com.example.librarymanagementsystem.domain;

/**
 * Strategy interface for calculating fines based on overdue days.
 */
public interface FineStrategy {
    double calculateFine(int overdueDays);
}
