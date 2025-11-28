package com.example.librarymanagementsystem.service;

import com.example.librarymanagementsystem.domain.Admin;
import com.example.librarymanagementsystem.domain.Book;
import com.example.librarymanagementsystem.domain.LibraryUser;
import com.example.librarymanagementsystem.domain.Loan;
import jakarta.mail.MessagingException;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Main application service for library operations
 * (Sprint 1 + Sprint 2 + Sprint 3).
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

    // Sprint 3: email notifications
    private final EmailService emailService;

    // ---------------------------------------------------------------------
    // Constructors
    // ---------------------------------------------------------------------

    /**
     * Constructor requiring an EmailService.
     * In production, pass SmtpEmailService to send real emails.
     * In tests, pass MockEmailService.
     */
    public LibraryService(EmailService emailService) {
        this.emailService = Objects.requireNonNull(emailService, "emailService must not be null");
        // default admin
        admins.add(new Admin("hods", "123"));
    }

    // ---------------------------------------------------------------------
    // Admin login/logout (US1.1, US1.2)
    // ---------------------------------------------------------------------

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

    // ---------------------------------------------------------------------
    // Book management (US1.3, US1.4)
    // ---------------------------------------------------------------------

    public void addBook(String title, String author, String isbn) {
        requireAdminLoggedIn();
        Objects.requireNonNull(title, "title must not be null");
        Objects.requireNonNull(author, "author must not be null");
        Objects.requireNonNull(isbn, "isbn must not be null");

        // (Optional) later: check duplicate ISBNs
        books.add(new Book(title, author, isbn));
    }

    public List<Book> getAllBooks() {
        return Collections.unmodifiableList(books);
    }

    public List<Book> searchByTitle(String titlePart) {
        String t = Objects.requireNonNull(titlePart, "titlePart must not be null")
                .trim().toLowerCase();
        return books.stream()
                .filter(b -> b.getTitle().toLowerCase().contains(t))
                .collect(Collectors.toList());
    }

    public List<Book> searchByAuthor(String authorPart) {
        String a = Objects.requireNonNull(authorPart, "authorPart must not be null")
                .trim().toLowerCase();
        return books.stream()
                .filter(b -> b.getAuthor().toLowerCase().contains(a))
                .collect(Collectors.toList());
    }

    public List<Book> searchByIsbn(String isbn) {
        String i = Objects.requireNonNull(isbn, "isbn must not be null");
        return books.stream()
                .filter(b -> b.getIsbn().equalsIgnoreCase(i))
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
    public Loan borrowBook(String userName, String isbn, LocalDate today) throws MessagingException {
        requireAdminLoggedIn();
        Objects.requireNonNull(userName, "userName must not be null");
        Objects.requireNonNull(isbn, "isbn must not be null");
        Objects.requireNonNull(today, "today must not be null");

        LibraryUser user = getOrCreateUser(userName);

        // We assume fines have been updated externally using updateFines(today).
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

        // Loan constructor enforces dueDate = borrowDate + 28 days
        Loan loan = new Loan(book, user, today);
        loans.add(loan);

        // Send real email (or mock) for borrow confirmation
        String subject = "Library loan confirmation";
        String body = "Dear " + user.getName() + ",\n\n" +
                "You have borrowed \"" + book.getTitle() + "\" (ISBN: " + book.getIsbn() + ").\n" +
                "Due date: " + loan.getDueDate() + ".\n\n" +
                "Happy reading!\nLibrary System";
        emailService.sendEmail(user.getEmail(), subject, body);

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

        fineByUser.forEach(LibraryUser::setFineBalance);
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
     *
     * Note: Does NOT recalculate fines; that must be done via updateFines(today).
     */
    public boolean canUserBorrow(String userName, LocalDate today) {
        Objects.requireNonNull(userName, "userName must not be null");
        Objects.requireNonNull(today, "today must not be null");
        LibraryUser user = getOrCreateUser(userName);
        return user.canBorrow();
    }

    // =====================================================================
    //                           SPRINT 3 (US3.1)
    // =====================================================================

    /**
     * US3.1 Send reminder
     *
     * As an administrator, send reminder emails to users with overdue books.
     *
     * Acceptance:
     *  - Message: "You have n overdue book(s)."
     *  - Email server (real or mock) records sent messages.
     */
    public void sendOverdueReminders(LocalDate today) throws MessagingException {
        Objects.requireNonNull(today, "today must not be null");

        // Group overdue loans by user
        Map<LibraryUser, List<Loan>> overdueLoansByUser = loans.stream()
                .filter(loan -> loan.isOverdue(today))
                .collect(Collectors.groupingBy(Loan::getBorrower));

        for (Map.Entry<LibraryUser, List<Loan>> entry : overdueLoansByUser.entrySet()) {
            LibraryUser user = entry.getKey();
            List<Loan> overdueLoans = entry.getValue();

            String subject = "📚 Library Overdue Reminder";
            StringBuilder body = new StringBuilder();
            body.append("Dear ").append(user.getName()).append(",\n\n");
            body.append("You have ").append(overdueLoans.size()).append(" overdue book(s):\n");

            for (Loan loan : overdueLoans) {
                body.append(" - \"").append(loan.getBook().getTitle())
                        .append("\" (ISBN: ").append(loan.getBook().getIsbn())
                        .append("), due on ").append(loan.getDueDate()).append("\n");
            }

            // Optional: include fine calculation
            double fine = overdueLoans.stream()
                    .mapToDouble(l -> l.calculateFine(today, DAILY_FINE_RATE))
                    .sum();
            if (fine > 0) {
                body.append("\nCurrent fine balance: $").append(fine).append("\n");
            }

            body.append("\nPlease return the books as soon as possible.\n\nLibrary System");

            // For testing, send to your Gmail instead of user.getEmail()
            emailService.sendEmail("h.badran456@gmail.com", subject, body.toString());

            System.out.println("✅ Overdue reminder sent for user: " + user.getName());
        }
    }
}
