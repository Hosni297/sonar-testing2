package com.example.librarymanagementsystem.domain;

import java.util.Objects;

public class LibraryUser {

    private final String name;
    private double fineBalance; // total unpaid fines

    public LibraryUser(String name) {
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.fineBalance = 0.0;
    }

    public String getName() {
        return name;
    }

    public double getFineBalance() {
        return fineBalance;
    }

    /**
     * User can borrow only if they have no outstanding fines.
     */
    public boolean canBorrow() {
        return fineBalance <= 0.0;
    }

    /**
     * Set fine balance (cannot go below zero).
     */
    public void setFineBalance(double fineBalance) {
        this.fineBalance = Math.max(0.0, fineBalance);
    }

    /**
     * Increase fine balance by a positive amount.
     */
    public void addFine(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Fine amount cannot be negative");
        }
        this.fineBalance += amount;
    }

    /**
     * Pay fine (full or partial). Payment must be positive.
     * Balance will never go below zero.
     */
    public void payFine(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }
        this.fineBalance -= amount;
        if (this.fineBalance < 0) {
            this.fineBalance = 0.0;
        }
    }

    @Override
    public String toString() {
        return "LibraryUser{" +
                "name='" + name + '\'' +
                ", fineBalance=" + fineBalance +
                '}';
    }
}
