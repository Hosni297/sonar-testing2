package com.example.librarymanagementsystem.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LibraryUser {

    private final String name;   // display name or username
    private final String email;  // real email address
    private double fineBalance;  // total unpaid fines
    private final List<Loan> loans = new ArrayList<>(); // قائمة القروض الحالية

    // Constructor
    public LibraryUser(String name, String email) {
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.email = Objects.requireNonNull(email, "email must not be null");
        this.fineBalance = 0.0;
    }

    public LibraryUser(String name) {
        this(name, name.toLowerCase().replace(" ", ".") + "@example.com");
    }

    // ===================== Getters =====================
    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public double getFineBalance() {
        return fineBalance;
    }

    public List<Loan> getLoans() {
        return loans;
    }

    // ===================== Loan Management =====================
    public void addLoan(Loan loan) {
        loans.add(loan);
    }

    public void removeLoan(Loan loan) {
        loans.remove(loan);
    }

    public boolean hasActiveLoans() {
        for (Loan loan : loans) {
            if (!loan.isReturned()) {
                return true;
            }
        }
        return false;
    }

    public boolean hasOverdueBooks(LocalDate today) {
        for (Loan loan : loans) {
            if (!loan.isReturned() && loan.isOverdue(today)) {
                return true;
            }
        }
        return false;
    }

    // ===================== Fine Management =====================
    public void setFineBalance(double fineBalance) {
        this.fineBalance = Math.max(0.0, fineBalance);
    }

    public void addFine(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Fine amount cannot be negative");
        }
        this.fineBalance += amount;
    }

    public void payFine(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }
        this.fineBalance -= amount;
        if (this.fineBalance < 0) {
            this.fineBalance = 0.0;
        }
    }

    // ===================== Borrowing Rules =====================
    /**
     * Check if user can borrow books (with date parameter)
     */
    public boolean canBorrow(LocalDate today) {
        return fineBalance <= 0.0 && !hasOverdueBooks(today);
    }

    /**
     * Overload: can borrow today (default = LocalDate.now())
     */
    public boolean canBorrow() {
        return canBorrow(LocalDate.now());
    }

    @Override
    public String toString() {
        return "LibraryUser{" +
                "name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", fineBalance=" + fineBalance +
                ", loans=" + loans +
                '}';
    }
}
