package com.example.librarymanagementsystem.domain;



import java.util.Objects;

/**
 * Represents a library administrator who can manage books and users.
 */
public class Admin {

    private final String username;
    private final String password; // in real life: never store plain text!

    public Admin(String username, String password) {
        this.username = Objects.requireNonNull(username);
        this.password = Objects.requireNonNull(password);
    }

    public String getUsername() {
        return username;
    }

    public boolean checkPassword(String rawPassword) {
        return this.password.equals(rawPassword);
    }
}

