package com.example.librarymanagementsystem.service;

import com.example.librarymanagementsystem.domain.*;
import jakarta.mail.MessagingException;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Main application service for library operations
 * (Sprint 1 + Sprint 2 + Sprint 3 + Sprint 4 + Sprint 5).
 */
public class LibraryService {

    private final List<Admin> admins = new ArrayList<>();
    private final List<Book> books = new ArrayList<>();
    private final List<CD> cds = new ArrayList<>();

    // Sprint 2 data
    private final List<Loan> loans = new ArrayList<>();
    private static final Map<String, LibraryUser> users = new HashMap<>();

    private Admin loggedInAdmin; // null = no admin logged in

    // Sprint 3: email notifications
    private final EmailService emailService;

    // ---------------------------------------------------------------------
    // Constructors
    // ---------------------------------------------------------------------

    public LibraryService(EmailService emailService) {
        this.emailService = Objects.requireNonNull(emailService, "emailService must not be null");
        admins.add(new Admin("hods", "123")); // default admin
    }

    // ---------------------------------------------------------------------
    // Admin login/logout (Sprint 1)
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
    // Book management (Sprint 1)
    // ---------------------------------------------------------------------

    public void addBook(String title, String author, String isbn) {
        requireAdminLoggedIn();
        Objects.requireNonNull(title);
        Objects.requireNonNull(author);
        Objects.requireNonNull(isbn);
        books.add(new Book(title, author, isbn));
    }

    public List<Book> getAllBooks() {
        return Collections.unmodifiableList(books);
    }

    public List<Book> searchByTitle(String titlePart) {
        String t = Objects.requireNonNull(titlePart).trim().toLowerCase();
        return books.stream().filter(b -> b.getTitle().toLowerCase().contains(t))
                .collect(Collectors.toList());
    }

    public List<Book> searchByAuthor(String authorPart) {
        String a = Objects.requireNonNull(authorPart).trim().toLowerCase();
        return books.stream().filter(b -> b.getAuthor().toLowerCase().contains(a))
                .collect(Collectors.toList());
    }

    public List<Book> searchByIsbn(String isbn) {
        String i = Objects.requireNonNull(isbn);
        return books.stream().filter(b -> b.getIsbn().equalsIgnoreCase(i))
                .collect(Collectors.toList());
    }

    // ---------------------------------------------------------------------
    // CD management (Sprint 5)
    // ---------------------------------------------------------------------

    public void addCD(String id, String title, String artist) {
        requireAdminLoggedIn();
        Objects.requireNonNull(id);
        Objects.requireNonNull(title);
        Objects.requireNonNull(artist);
        cds.add(new CD(id, title, artist));
    }

    public List<CD> getAllCDs() {
        return Collections.unmodifiableList(cds);
    }

    public Loan borrowCD(String userName, String cdId, LocalDate today) throws MessagingException {
        requireAdminLoggedIn();
        Objects.requireNonNull(userName);
        Objects.requireNonNull(cdId);
        Objects.requireNonNull(today);

        LibraryUser user = getOrCreateUser(userName);

        updateFines(today);

        if (!user.canBorrow(today)) {
            throw new IllegalStateException("User has overdue items or unpaid fines and cannot borrow.");
        }

        CD cd = cds.stream()
                .filter(c -> c.getId().equalsIgnoreCase(cdId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("CD with ID " + cdId + " not found"));

        boolean alreadyBorrowed = loans.stream()
                .anyMatch(loan -> !loan.isReturned() && loan.getItem() instanceof CD
                        && loan.getItem().getId().equalsIgnoreCase(cdId));

        if (alreadyBorrowed) {
            throw new IllegalStateException("CD with ID " + cdId + " is already borrowed.");
        }

        Loan loan = new Loan(cd, user, today);
        loans.add(loan);
        user.addLoan(loan);

        String subject = "Library CD loan confirmation";
        String body = "Dear " + user.getName() + ",\n\n" +
                "You have borrowed CD \"" + cd.getTitle() + "\" by " + cd.getArtist() + ".\n" +
                "Due date: " + loan.getDueDate() + ".\n\n" +
                "Enjoy listening!\nLibrary System";
        emailService.sendEmail(user.getEmail(), subject, body);

        return loan;
    }

    // =====================================================================
    // Sprint 2: Borrowing & Overdue
    // =====================================================================

    LibraryUser getOrCreateUser(String userName) {
        return users.computeIfAbsent(userName, LibraryUser::new);
    }

    public Loan borrowBook(String userName, String isbn, LocalDate today) throws MessagingException {
        requireAdminLoggedIn();
        Objects.requireNonNull(userName);
        Objects.requireNonNull(isbn);
        Objects.requireNonNull(today);

        LibraryUser user = getOrCreateUser(userName);

        updateFines(today);

        if (!user.canBorrow(today)) {
            throw new IllegalStateException("User has overdue books or unpaid fines and cannot borrow.");
        }

        Book book = books.stream()
                .filter(b -> b.getIsbn().equalsIgnoreCase(isbn))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Book with ISBN " + isbn + " not found"));

        boolean alreadyBorrowed = loans.stream()
                .anyMatch(loan -> !loan.isReturned() && loan.getBook().getIsbn().equalsIgnoreCase(isbn));

        if (alreadyBorrowed) {
            throw new IllegalStateException("Book with ISBN " + isbn + " is already borrowed.");
        }

        Loan loan = new Loan(book, user, today);
        loans.add(loan);
        user.addLoan(loan);

        String subject = "Library loan confirmation";
        String body = "Dear " + user.getName() + ",\n\n" +
                "You have borrowed \"" + book.getTitle() + "\" (ISBN: " + book.getIsbn() + ").\n" +
                "Due date: " + loan.getDueDate() + ".\n\n" +
                "Happy reading!\nLibrary System";
        emailService.sendEmail(user.getEmail(), subject, body);

        return loan;
    }

    public void returnBook(String isbn, LocalDate returnDate) {
        requireAdminLoggedIn();
        Objects.requireNonNull(isbn);
        Objects.requireNonNull(returnDate);

        Loan activeLoan = loans.stream()
                .filter(loan -> !loan.isReturned() && loan.getBook().getIsbn().equalsIgnoreCase(isbn))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("No active loan found for ISBN " + isbn));

        activeLoan.markReturned(returnDate);
    }

    public List<Loan> getActiveLoans() {
        return loans.stream().filter(loan -> !loan.isReturned())
                .collect(Collectors.toUnmodifiableList());
    }

    public List<Loan> getOverdueLoans(LocalDate today) {
        Objects.requireNonNull(today);
        return loans.stream().filter(loan -> loan.isOverdue(today))
                .collect(Collectors.toUnmodifiableList());
    }

    public void updateFines(LocalDate today) {
        Objects.requireNonNull(today);
        users.values().forEach(user -> user.setFineBalance(0.0));

        Map<LibraryUser, Double> fineByUser = new HashMap<>();
        for (Loan loan : loans) {
            LibraryItem item = loan.getItem();
            FineStrategy strategy;
            if (item instanceof Book) {
                strategy = new BookFineStrategy();
            } else if (item instanceof CD) {
                strategy = new CDFineStrategy();
            } else {
                throw new IllegalStateException("Unknown item type");
            }

            double fine = loan.calculateFine(today, strategy);
            if (fine > 0) {
                LibraryUser borrower = loan.getBorrower();
                fineByUser.merge(borrower, fine, Double::sum);
            }
        }
        fineByUser.forEach(LibraryUser::setFineBalance);
    }

    public void payFine(String userName, double amount) {
        Objects.requireNonNull(userName);
        LibraryUser user = getOrCreateUser(userName);
        user.payFine(amount);
    }

    public double getFineBalance(String userName) {
        Objects.requireNonNull(userName);
        LibraryUser user = getOrCreateUser(userName);
        return user.getFineBalance();
    }

    // =====================================================================
    // Sprint 3: Reminders
    // =====================================================================

    public void sendOverdueReminders(LocalDate today) throws MessagingException {
        Objects.requireNonNull(today);

        Map<LibraryUser, List<Loan>> overdueLoansByUser = loans.stream()
                .filter(loan -> loan.isOverdue(today))
                .collect(Collectors.groupingBy(Loan::getBorrower));

        for (Map.Entry<LibraryUser, List<Loan>> entry : overdueLoansByUser.entrySet()) {
            LibraryUser user = entry.getKey();
            List<Loan> overdueLoans = entry.getValue();

            String subject = "📚 Library Overdue Reminder";
            StringBuilder body = new StringBuilder();

            body.append("Dear ").append(user.getName()).append(",\n\n");
            body.append("You have ").append(overdueLoans.size()).append(" overdue item(s):\n\n");

            for (Loan loan : overdueLoans) {

                long overdueDays = loan.getOverdueDays(today);

                FineStrategy strategy =
                        (loan.getItem() instanceof Book)
                                ? new BookFineStrategy()
                                : new CDFineStrategy();

                double fine = loan.calculateFine(today, strategy);

                body.append(" - \"").append(loan.getItem().getTitle())
                        .append("\" (ID: ").append(loan.getItem().getId()).append(")")
                        .append(" — Overdue by ").append(overdueDays).append(" days")
                        .append(" — Fine: ").append(fine)
                        .append("\n");
            }

            body.append("\nPlease return the items and pay your fines as soon as possible.\n");
            emailService.sendEmail(user.getEmail(), subject, body.toString());
        }
    }
    public static void addUser(LibraryUser user) {
        users.put(user.getName(), user);
    }



    // =====================================================================
    // Sprint 4: Advanced Borrowing Rules
    // =====================================================================

    /**
     * US4.1: Check if a user can borrow new items
     * - Cannot borrow if overdue items or unpaid fines
     */
    public boolean canBorrowLibraryUser(String userName, LocalDate today) {
        Objects.requireNonNull(userName);
        Objects.requireNonNull(today);

        LibraryUser user = getOrCreateUser(userName);
        return user.canBorrow(today);
    }

    /**
     * US4.2: Check if user has overdue items
     */
    public boolean userHasOverdueBooks(String userName, LocalDate today) {
        LibraryUser user = getOrCreateUser(userName);
        return user.hasOverdueBooks(today);
    }

    /**
     * US4.3: Get user's unpaid fines
     */
    public double getUserUnpaidFines(String userName) {
        LibraryUser user = getOrCreateUser(userName);
        return user.getFineBalance();
    }

    /**
     * US4.4: Unregister a user
     * - Only admins can unregister.
     * - Users with active loans or unpaid fines cannot be unregistered.
     */
    public void unregisterUser(String username) {
        if (loggedInAdmin == null) {
            throw new IllegalStateException("Admin must be logged in");
        }
        LibraryUser user = users.get(username);
        if (user == null) {
            throw new NoSuchElementException("User " + username + " not found");
        }
        boolean hasActiveLoans = loans.stream()
                .anyMatch(loan -> loan.getBorrower().equals(user) && !loan.isReturned());
        if (hasActiveLoans) {
            throw new IllegalStateException("Cannot unregister user with active loans");
        }
        if (user.getFineBalance() > 0.0) {
            throw new IllegalStateException("Cannot unregister user with unpaid fines");
        }
        users.remove(username);
    }

    private boolean currentUserIsAdmin() {
        return loggedInAdmin != null;
    }
}
