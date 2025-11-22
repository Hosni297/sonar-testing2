package com.example.librarymanagementsystem.service;



import com.example.librarymanagementsystem.domain.Admin;
import com.example.librarymanagementsystem.domain.Book;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Main application service for library operations (Sprint 1).
 */
public class LibraryService {

    private final List<Admin> admins = new ArrayList<>();
    private final List<Book> books = new ArrayList<>();

    private Admin loggedInAdmin; // null = no admin logged in

    public LibraryService() {
        // for now, we can hardcode a default admin
        admins.add(new Admin("hods", "123"));
    }

    // ---------- Admin login/logout (US1.1, US1.2) ----------

    public boolean login(String username, String password) {
        for (Admin admin : admins) {
            if (admin.getUsername().equals(username) && admin.checkPassword(password)) {
                loggedInAdmin = admin;
                return true;
            }
        }
        return false;
    }

    public void logout() {
        loggedInAdmin = null;
    }

    public boolean isAdminLoggedIn() {
        return loggedInAdmin != null;
    }

    private void requireAdminLoggedIn() {
        if (loggedInAdmin == null) {
            throw new IllegalStateException("Admin must be logged in to perform this action.");
        }
    }

    // ---------- Book management (US1.3, US1.4) ----------

    public void addBook(String title, String author, String isbn) {
        requireAdminLoggedIn();
        // You might want to check duplicate ISBNs later
        books.add(new Book(title, author, isbn));
    }

    public List<Book> getAllBooks() {
        return Collections.unmodifiableList(books);
    }

    public List<Book> searchByTitle(String titlePart) {
        String t = titlePart.trim().toLowerCase();
        return books.stream()
                .filter(b -> b.getTitle().toLowerCase().contains(t))
                .collect(Collectors.toList());
    }


    public List<Book> searchByAuthor(String authorPart) {
        String a = authorPart.trim().toLowerCase();  // <-- trim added
        return books.stream()
                .filter(b -> b.getAuthor().toLowerCase().contains(a))
                .collect(Collectors.toList());
    }

    //hello
    public List<Book> searchByIsbn(String isbn) {
        return books.stream()
                .filter(b -> b.getIsbn().equalsIgnoreCase(isbn))
                .collect(Collectors.toList());
    }
}

