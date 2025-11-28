package com.example.librarymanagementsystem.domain;

import java.util.Objects;

public class LibraryUser {

    private final String name;   // display name or username
    private final String email;  // real email address
    private double fineBalance;  // total unpaid fines

    // Constructor that requires both name and email
    public LibraryUser(String name, String email) {
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.email = Objects.requireNonNull(email, "email must not be null");
        this.fineBalance = 0.0;
    }

    // Optional convenience constructor: auto-generate email if not provided
    public LibraryUser(String name) {
        this(name, name.toLowerCase().replace(" ", ".") + "@example.com");
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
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
                ", email='" + email + '\'' +
                ", fineBalance=" + fineBalance +
                '}';
    }
}
