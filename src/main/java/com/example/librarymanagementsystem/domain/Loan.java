package com.example.librarymanagementsystem.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class Loan {

    private final Book book;
    private final LibraryUser borrower;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;

    private boolean returned;
    private LocalDate returnDate;

    public static final int BORROW_PERIOD_DAYS = 28;

    public Loan(Book book,
                LibraryUser borrower,
                LocalDate borrowDate) {

        this.book = Objects.requireNonNull(book, "book must not be null");
        this.borrower = Objects.requireNonNull(borrower, "borrower must not be null");
        this.borrowDate = Objects.requireNonNull(borrowDate, "borrowDate must not be null");
        this.dueDate = borrowDate.plusDays(BORROW_PERIOD_DAYS);
        this.returned = false;
    }

    public Book getBook() {
        return book;
    }

    public LibraryUser getBorrower() {
        return borrower;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public boolean isReturned() {
        return returned;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void markReturned(LocalDate returnDate) {
        this.returnDate = Objects.requireNonNull(returnDate, "returnDate must not be null");
        this.returned = true;
    }

    /**
     * Overdue rule:
     * - Borrowed for 28 days
     * - Overdue if today is strictly after due date (i.e. 29+ days after borrow date).
     */
    public boolean isOverdue(LocalDate today) {
        Objects.requireNonNull(today, "today must not be null");
        if (returned) {
            return false;
        }
        return today.isAfter(dueDate);
    }

    /**
     * Calculate fine as (days overdue * dailyRate).
     * If not overdue or negative dailyRate, fine is 0.
     */
    public double calculateFine(LocalDate today, double dailyRate) {
        Objects.requireNonNull(today, "today must not be null");
        if (dailyRate < 0) {
            throw new IllegalArgumentException("dailyRate cannot be negative");
        }
        if (!isOverdue(today)) {
            return 0.0;
        }
        long daysOverdue = ChronoUnit.DAYS.between(dueDate, today);
        if (daysOverdue <= 0) {
            return 0.0;
        }
        return daysOverdue * dailyRate;
    }

    @Override
    public String toString() {
        return "Loan{" +
                "book=" + book.getTitle() +
                ", borrower=" + borrower.getName() +
                ", borrowDate=" + borrowDate +
                ", dueDate=" + dueDate +
                ", returned=" + returned +
                '}';
    }
}
