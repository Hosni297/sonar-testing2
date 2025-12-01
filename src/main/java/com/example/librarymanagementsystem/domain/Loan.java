package com.example.librarymanagementsystem.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class Loan {

    private final LibraryItem item;       // بدل Book صار عام لأي نوع وسائط
    private final LibraryUser borrower;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;

    private boolean returned;
    private LocalDate returnDate;

    public Loan(LibraryItem item,
                LibraryUser borrower,
                LocalDate borrowDate) {

        this.item = Objects.requireNonNull(item, "item must not be null");
        this.borrower = Objects.requireNonNull(borrower, "borrower must not be null");
        this.borrowDate = Objects.requireNonNull(borrowDate, "borrowDate must not be null");
        this.dueDate = borrowDate.plusDays(item.getDueDays()); // يعتمد على نوع الوسيط
        this.returned = false;
    }

    // Getter عام
    public LibraryItem getItem() {
        return item;
    }

    // إبقاء getBook() مؤقتًا عشان الكود القديم ما ينكسر
    public Book getBook() {
        if (item instanceof Book) {
            return (Book) item;
        }
        throw new IllegalStateException("This loan is not for a Book");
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
        item.returnItem(); // تحديث حالة العنصر نفسه
    }

    public boolean isOverdue(LocalDate today) {
        Objects.requireNonNull(today, "today must not be null");
        if (returned) {
            return false;
        }
        return today.isAfter(dueDate);
    }

    public double calculateFine(LocalDate today, FineStrategy strategy) {
        Objects.requireNonNull(today, "today must not be null");
        Objects.requireNonNull(strategy, "strategy must not be null");

        if (!isOverdue(today)) {
            return 0.0;
        }
        long daysOverdue = ChronoUnit.DAYS.between(dueDate, today);
        if (daysOverdue <= 0) {
            return 0.0;
        }
        return strategy.calculateFine((int) daysOverdue);
    }

    @Override
    public String toString() {
        return "Loan{" +
                "item=" + item.getTitle() +
                ", borrower=" + borrower.getName() +
                ", borrowDate=" + borrowDate +
                ", dueDate=" + dueDate +
                ", returned=" + returned +
                '}';
    }
    public int getOverdueDays(LocalDate today) {
        Objects.requireNonNull(today, "today must not be null");

        if (!isOverdue(today)) {
            return 0;
        }

        return (int) ChronoUnit.DAYS.between(dueDate, today);
    }

}
