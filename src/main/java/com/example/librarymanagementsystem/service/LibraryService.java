package com.example.librarymanagementsystem.service;

import com.example.librarymanagementsystem.domain.Admin;
import com.example.librarymanagementsystem.domain.Book;
import com.example.librarymanagementsystem.domain.LibraryUser;
import com.example.librarymanagementsystem.domain.Loan;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Main application service for library operations (Sprint 1 + Sprint 2).
 */
public class LibraryService {

    private final List<Admin> admins = new ArrayList<>();
    private final List<Book> books = new ArrayList<>();

    // Sprint 2 data
    private final List<Loan> loans = new ArrayList<>();
    private final Map<String, LibraryUser> users = new HashMap<>();

    private Admin loggedInAdmin; // null = no admin logged in

    // Fine configuration
    private static final double DAILY_FINE_RATE = 1.0; // can change later if needed

    public LibraryService() {
        // default admin for now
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
        // (Optional) later: check duplicate ISBNs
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
        String a = authorPart.trim().toLowerCase();
        return books.stream()
                .filter(b -> b.getAuthor().toLowerCase().contains(a))
                .collect(Collectors.toList());
    }

    public List<Book> searchByIsbn(String isbn) {
        return books.stream()
                .filter(b -> b.getIsbn().equalsIgnoreCase(isbn))
                .collect(Collectors.toList());
    }

    // =====================================================================
    //                           SPRINT 2
    // =====================================================================

    // ---------- Helper: users ----------

    private LibraryUser getOrCreateUser(String userName) {
        return users.computeIfAbsent(userName, LibraryUser::new);
    }

    // ---------- US2.1 Borrow book (28 days) ----------

    /**
     * Borrow a book for exactly 28 days.
     * Acceptance: Book marked as borrowed, due date = today + 28 days.
     */
    public Loan borrowBook(String userName, String isbn, LocalDate today) {
        requireAdminLoggedIn();
        Objects.requireNonNull(userName, "userName must not be null");
        Objects.requireNonNull(isbn, "isbn must not be null");
        Objects.requireNonNull(today, "today must not be null");

        LibraryUser user = getOrCreateUser(userName);

        // ❌ REMOVE this:
        // updateFines(today);

        if (!user.canBorrow()) {
            throw new IllegalStateException("User has outstanding fines and cannot borrow.");
        }

        // find book
        Book book = books.stream()
                .filter(b -> b.getIsbn().equalsIgnoreCase(isbn))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Book with ISBN " + isbn + " not found"));

        // check if book already borrowed (active loan)
        boolean alreadyBorrowed = loans.stream()
                .anyMatch(loan -> !loan.isReturned()
                        && loan.getBook().getIsbn().equalsIgnoreCase(isbn));

        if (alreadyBorrowed) {
            throw new IllegalStateException("Book with ISBN " + isbn + " is already borrowed.");
        }

        Loan loan = new Loan(book, user, today);
        loans.add(loan);
        return loan;
    }


    /**
     * Return a borrowed book by ISBN.
     */
    public void returnBook(String isbn, LocalDate returnDate) {
        requireAdminLoggedIn();
        Objects.requireNonNull(isbn, "isbn must not be null");
        Objects.requireNonNull(returnDate, "returnDate must not be null");

        Loan activeLoan = loans.stream()
                .filter(loan -> !loan.isReturned()
                        && loan.getBook().getIsbn().equalsIgnoreCase(isbn))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException(
                        "No active loan found for ISBN " + isbn));

        activeLoan.markReturned(returnDate);
    }

    /**
     * Get all active (not returned) loans.
     */
    public List<Loan> getActiveLoans() {
        return loans.stream()
                .filter(loan -> !loan.isReturned())
                .collect(Collectors.toUnmodifiableList());
    }

    // ---------- US2.2 Overdue book detection (> 28 days) ----------

    /**
     * Overdue = borrowed for more than 28 days.
     * Acceptance: If current date advanced 29+ days → book is overdue.
     */
    public List<Loan> getOverdueLoans(LocalDate today) {
        Objects.requireNonNull(today, "today must not be null");
        return loans.stream()
                .filter(loan -> loan.isOverdue(today))
                .collect(Collectors.toUnmodifiableList());
    }

    // ---------- US2.3 Pay fine ----------

    /**
     * Recalculate fines for all users at date 'today'.
     * Fine = sum of (days overdue * dailyRate) for each overdue loan.
     * This keeps each user's fineBalance consistent with the current date.
     */
    public void updateFines(LocalDate today) {
        Objects.requireNonNull(today, "today must not be null");

        // reset all balances to 0, then recalculate
        users.values().forEach(user -> user.setFineBalance(0.0));

        Map<LibraryUser, Double> fineByUser = new HashMap<>();

        for (Loan loan : loans) {
            double fine = loan.calculateFine(today, DAILY_FINE_RATE);
            if (fine > 0) {
                LibraryUser borrower = loan.getBorrower();
                fineByUser.merge(borrower, fine, Double::sum);
            }
        }

        fineByUser.forEach((user, fine) -> user.setFineBalance(fine));
    }

    /**
     * Pay a fine (full or partial) for a given user.
     * Acceptance: Fine balance decreases.
     */
    public void payFine(String userName, double amount) {
        Objects.requireNonNull(userName, "userName must not be null");
        LibraryUser user = getOrCreateUser(userName);
        user.payFine(amount);
    }

    /**
     * Get the current fine balance for a user.
     */
    public double getFineBalance(String userName) {
        Objects.requireNonNull(userName, "userName must not be null");
        LibraryUser user = getOrCreateUser(userName);
        return user.getFineBalance();
    }

    /**
     * Check whether user is allowed to borrow at given date.
     * Acceptance: user can borrow only after full payment (fineBalance == 0).
     */
    public boolean canUserBorrow(String userName, LocalDate today) {
        Objects.requireNonNull(userName, "userName must not be null");
        Objects.requireNonNull(today, "today must not be null");

        // Do NOT recalculate fines here; just use current balance
        LibraryUser user = getOrCreateUser(userName);
        return user.canBorrow();
    }

}
