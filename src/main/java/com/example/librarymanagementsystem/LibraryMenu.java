package com.example.librarymanagementsystem;

import com.example.librarymanagementsystem.domain.Book;
import com.example.librarymanagementsystem.domain.CD;
import com.example.librarymanagementsystem.domain.LibraryUser;
import com.example.librarymanagementsystem.domain.Loan;
import com.example.librarymanagementsystem.service.EmailService;
import com.example.librarymanagementsystem.service.LibraryService;
import com.example.librarymanagementsystem.service.SmtpEmailService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class LibraryMenu {
    
    private LibraryService libraryService;
    private Scanner scanner;
    private boolean running;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    public LibraryMenu() {
        // Initialize email service and library service
        String fromEmail = "h.badran456@gmail.com";
        String appPassword = "sxsjgyzczhfuauzd";
        EmailService emailService = new SmtpEmailService(fromEmail, appPassword);
        libraryService = new LibraryService(emailService);
        scanner = new Scanner(System.in);
        running = true;
    }
    
    public void start() {
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║         Welcome to Library Management System                ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println();
        
        while (running) {
            if (!libraryService.isAdminLoggedIn()) {
                showLoginMenu();
            } else {
                showMainMenu();
            }
        }
        
        scanner.close();
        System.out.println("\nThank you for using Library Management System!");
    }
    
    private void showLoginMenu() {
        System.out.println("\n═══════════════════════════════════════════════════════════");
        System.out.println("                        LOGIN MENU");
        System.out.println("═══════════════════════════════════════════════════════════");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();
        
        boolean success = libraryService.login(username, password);
        if (success) {
            System.out.println("\n✓ Login successful! Welcome, " + username);
        } else {
            System.out.println("\n✗ Login failed! Invalid credentials.");
        }
    }
    
    private void showMainMenu() {
        System.out.println("\n═══════════════════════════════════════════════════════════");
        System.out.println("                        MAIN MENU");
        System.out.println("═══════════════════════════════════════════════════════════");
        System.out.println("1.  Book Management");
        System.out.println("2.  CD Management");
        System.out.println("3.  Borrowing");
        System.out.println("4.  Returning");
        System.out.println("5.  Loans & Overdue");
        System.out.println("6.  Fines Management");
        System.out.println("7.  User Management");
        System.out.println("8.  Logout");
        System.out.println("0.  Exit");
        System.out.println("═══════════════════════════════════════════════════════════");
        System.out.print("Select an option: ");
        
        String choice = scanner.nextLine().trim();
        
        switch (choice) {
            case "1":
                bookManagementMenu();
                break;
            case "2":
                cdManagementMenu();
                break;
            case "3":
                borrowingMenu();
                break;
            case "4":
                returningMenu();
                break;
            case "5":
                loansMenu();
                break;
            case "6":
                finesMenu();
                break;
            case "7":
                userManagementMenu();
                break;
            case "8":
                libraryService.logout();
                System.out.println("\n✓ Logged out successfully");
                break;
            case "0":
                running = false;
                break;
            default:
                System.out.println("\n✗ Invalid option. Please try again.");
        }
    }
    
    // ==================== Book Management ====================
    
    private void bookManagementMenu() {
        while (true) {
            System.out.println("\n═══════════════════════════════════════════════════════════");
            System.out.println("                    BOOK MANAGEMENT");
            System.out.println("═══════════════════════════════════════════════════════════");
            System.out.println("1. Add Book");
            System.out.println("2. View All Books");
            System.out.println("3. Search Books");
            System.out.println("0. Back to Main Menu");
            System.out.print("Select an option: ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    addBook();
                    break;
                case "2":
                    viewAllBooks();
                    break;
                case "3":
                    searchBooks();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("\n✗ Invalid option. Please try again.");
            }
        }
    }
    
    private void addBook() {
        System.out.println("\n--- Add New Book ---");
        System.out.print("Title: ");
        String title = scanner.nextLine().trim();
        System.out.print("Author: ");
        String author = scanner.nextLine().trim();
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine().trim();
        
        try {
            libraryService.addBook(title, author, isbn);
            System.out.println("\n✓ Book added successfully: " + title);
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }
    
    private void viewAllBooks() {
        System.out.println("\n--- All Books ---");
        List<Book> books = libraryService.getAllBooks();
        if (books.isEmpty()) {
            System.out.println("No books in the library.");
        } else {
            System.out.printf("%-30s %-25s %-20s%n", "Title", "Author", "ISBN");
            System.out.println("─────────────────────────────────────────────────────────────────────────");
            for (Book book : books) {
                System.out.printf("%-30s %-25s %-20s%n", 
                    book.getTitle(), book.getAuthor(), book.getIsbn());
            }
            System.out.println("\nTotal: " + books.size() + " book(s)");
        }
    }
    
    private void searchBooks() {
        System.out.println("\n--- Search Books ---");
        System.out.print("Enter search term (title, author, or ISBN): ");
        String searchTerm = scanner.nextLine().trim();
        
        if (searchTerm.isEmpty()) {
            System.out.println("\n✗ Search term cannot be empty.");
            return;
        }
        
        try {
            List<Book> results = libraryService.searchByTitle(searchTerm);
            if (results.isEmpty()) {
                results = libraryService.searchByAuthor(searchTerm);
            }
            if (results.isEmpty()) {
                results = libraryService.searchByIsbn(searchTerm);
            }
            
            if (results.isEmpty()) {
                System.out.println("\nNo books found matching: " + searchTerm);
            } else {
                System.out.println("\n--- Search Results ---");
                System.out.printf("%-30s %-25s %-20s%n", "Title", "Author", "ISBN");
                System.out.println("─────────────────────────────────────────────────────────────────────────");
                for (Book book : results) {
                    System.out.printf("%-30s %-25s %-20s%n", 
                        book.getTitle(), book.getAuthor(), book.getIsbn());
                }
                System.out.println("\nFound: " + results.size() + " book(s)");
            }
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }
    
    // ==================== CD Management ====================
    
    private void cdManagementMenu() {
        while (true) {
            System.out.println("\n═══════════════════════════════════════════════════════════");
            System.out.println("                     CD MANAGEMENT");
            System.out.println("═══════════════════════════════════════════════════════════");
            System.out.println("1. Add CD");
            System.out.println("2. View All CDs");
            System.out.println("0. Back to Main Menu");
            System.out.print("Select an option: ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    addCD();
                    break;
                case "2":
                    viewAllCDs();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("\n✗ Invalid option. Please try again.");
            }
        }
    }
    
    private void addCD() {
        System.out.println("\n--- Add New CD ---");
        System.out.print("CD ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Title: ");
        String title = scanner.nextLine().trim();
        System.out.print("Artist: ");
        String artist = scanner.nextLine().trim();
        
        try {
            libraryService.addCD(id, title, artist);
            System.out.println("\n✓ CD added successfully: " + title);
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }
    
    private void viewAllCDs() {
        System.out.println("\n--- All CDs ---");
        List<CD> cds = libraryService.getAllCDs();
        if (cds.isEmpty()) {
            System.out.println("No CDs in the library.");
        } else {
            System.out.printf("%-15s %-30s %-25s%n", "CD ID", "Title", "Artist");
            System.out.println("─────────────────────────────────────────────────────────────────────────");
            for (CD cd : cds) {
                System.out.printf("%-15s %-30s %-25s%n", 
                    cd.getId(), cd.getTitle(), cd.getArtist());
            }
            System.out.println("\nTotal: " + cds.size() + " CD(s)");
        }
    }
    
    // ==================== Borrowing ====================
    
    private void borrowingMenu() {
        while (true) {
            System.out.println("\n═══════════════════════════════════════════════════════════");
            System.out.println("                       BORROWING");
            System.out.println("═══════════════════════════════════════════════════════════");
            System.out.println("1. Borrow Book");
            System.out.println("2. Borrow CD");
            System.out.println("0. Back to Main Menu");
            System.out.print("Select an option: ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    borrowBook();
                    break;
                case "2":
                    borrowCD();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("\n✗ Invalid option. Please try again.");
            }
        }
    }
    
    private void borrowBook() {
        System.out.println("\n--- Borrow Book ---");
        System.out.print("User Name: ");
        String userName = scanner.nextLine().trim();
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine().trim();
        
        try {
            Loan loan = libraryService.borrowBook(userName, isbn, LocalDate.now());
            System.out.println("\n✓ Book borrowed successfully!");
            System.out.println("  Due Date: " + loan.getDueDate().format(dateFormatter));
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }
    
    private void borrowCD() {
        System.out.println("\n--- Borrow CD ---");
        System.out.print("User Name: ");
        String userName = scanner.nextLine().trim();
        System.out.print("CD ID: ");
        String cdId = scanner.nextLine().trim();
        
        try {
            Loan loan = libraryService.borrowCD(userName, cdId, LocalDate.now());
            System.out.println("\n✓ CD borrowed successfully!");
            System.out.println("  Due Date: " + loan.getDueDate().format(dateFormatter));
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }
    
    // ==================== Returning ====================
    
    private void returningMenu() {
        System.out.println("\n--- Return Book ---");
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine().trim();
        
        try {
            libraryService.returnBook(isbn, LocalDate.now());
            System.out.println("\n✓ Book returned successfully!");
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }
    
    // ==================== Loans & Overdue ====================
    
    private void loansMenu() {
        while (true) {
            System.out.println("\n═══════════════════════════════════════════════════════════");
            System.out.println("                    LOANS & OVERDUE");
            System.out.println("═══════════════════════════════════════════════════════════");
            System.out.println("1. View Active Loans");
            System.out.println("2. View Overdue Loans");
            System.out.println("3. Send Overdue Reminders");
            System.out.println("4. Update All Fines");
            System.out.println("0. Back to Main Menu");
            System.out.print("Select an option: ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    viewActiveLoans();
                    break;
                case "2":
                    viewOverdueLoans();
                    break;
                case "3":
                    sendOverdueReminders();
                    break;
                case "4":
                    updateAllFines();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("\n✗ Invalid option. Please try again.");
            }
        }
    }
    
    private void viewActiveLoans() {
        System.out.println("\n--- Active Loans ---");
        List<Loan> loans = libraryService.getActiveLoans();
        if (loans.isEmpty()) {
            System.out.println("No active loans.");
        } else {
            System.out.printf("%-30s %-20s %-15s %-15s%n", "Item", "Borrower", "Borrow Date", "Due Date");
            System.out.println("────────────────────────────────────────────────────────────────────────────────────────────");
            for (Loan loan : loans) {
                System.out.printf("%-30s %-20s %-15s %-15s%n",
                    loan.getItem().getTitle(),
                    loan.getBorrower().getName(),
                    loan.getBorrowDate().format(dateFormatter),
                    loan.getDueDate().format(dateFormatter));
            }
            System.out.println("\nTotal: " + loans.size() + " active loan(s)");
        }
    }
    
    private void viewOverdueLoans() {
        System.out.println("\n--- Overdue Loans ---");
        List<Loan> overdueLoans = libraryService.getOverdueLoans(LocalDate.now());
        if (overdueLoans.isEmpty()) {
            System.out.println("No overdue loans.");
        } else {
            System.out.printf("%-30s %-20s %-15s%n", "Item", "Borrower", "Days Overdue");
            System.out.println("─────────────────────────────────────────────────────────────────────");
            for (Loan loan : overdueLoans) {
                int daysOverdue = loan.getOverdueDays(LocalDate.now());
                System.out.printf("%-30s %-20s %-15d%n",
                    loan.getItem().getTitle(),
                    loan.getBorrower().getName(),
                    daysOverdue);
            }
            System.out.println("\nTotal: " + overdueLoans.size() + " overdue loan(s)");
        }
    }
    
    private void sendOverdueReminders() {
        System.out.println("\n--- Send Overdue Reminders ---");
        try {
            libraryService.sendOverdueReminders(LocalDate.now());
            System.out.println("\n✓ Overdue reminders sent successfully!");
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }
    
    private void updateAllFines() {
        System.out.println("\n--- Update All Fines ---");
        try {
            libraryService.updateFines(LocalDate.now());
            System.out.println("\n✓ All fines updated successfully!");
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }
    
    // ==================== Fines Management ====================
    
    private void finesMenu() {
        while (true) {
            System.out.println("\n═══════════════════════════════════════════════════════════");
            System.out.println("                    FINES MANAGEMENT");
            System.out.println("═══════════════════════════════════════════════════════════");
            System.out.println("1. Check Fine Balance");
            System.out.println("2. Pay Fine");
            System.out.println("0. Back to Main Menu");
            System.out.print("Select an option: ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    checkFine();
                    break;
                case "2":
                    payFine();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("\n✗ Invalid option. Please try again.");
            }
        }
    }
    
    private void checkFine() {
        System.out.println("\n--- Check Fine Balance ---");
        System.out.print("User Name: ");
        String userName = scanner.nextLine().trim();
        
        try {
            libraryService.updateFines(LocalDate.now());
            double fine = libraryService.getFineBalance(userName);
            System.out.println("\nFine Balance for " + userName + ": " + String.format("%.2f", fine) + " NIS");
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }
    
    private void payFine() {
        System.out.println("\n--- Pay Fine ---");
        System.out.print("User Name: ");
        String userName = scanner.nextLine().trim();
        System.out.print("Amount: ");
        String amountText = scanner.nextLine().trim();
        
        try {
            double amount = Double.parseDouble(amountText);
            libraryService.payFine(userName, amount);
            double remainingFine = libraryService.getFineBalance(userName);
            System.out.println("\n✓ Fine payment processed!");
            System.out.println("  Remaining Fine: " + String.format("%.2f", remainingFine) + " NIS");
        } catch (NumberFormatException e) {
            System.out.println("\n✗ Error: Invalid amount format");
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }
    
    // ==================== User Management ====================
    
    private void userManagementMenu() {
        while (true) {
            System.out.println("\n═══════════════════════════════════════════════════════════");
            System.out.println("                   USER MANAGEMENT");
            System.out.println("═══════════════════════════════════════════════════════════");
            System.out.println("1. Unregister User");
            System.out.println("2. Check Borrow Status");
            System.out.println("0. Back to Main Menu");
            System.out.print("Select an option: ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    unregisterUser();
                    break;
                case "2":
                    checkBorrowStatus();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("\n✗ Invalid option. Please try again.");
            }
        }
    }
    
    private void unregisterUser() {
        System.out.println("\n--- Unregister User ---");
        System.out.print("User Name: ");
        String userName = scanner.nextLine().trim();
        
        try {
            libraryService.unregisterUser(userName);
            System.out.println("\n✓ User " + userName + " unregistered successfully!");
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        } ///
    }
    
    private void checkBorrowStatus() {
        System.out.println("\n--- Check Borrow Status ---");
        System.out.print("User Name: ");
        String userName = scanner.nextLine().trim();
        
        try {
            boolean canBorrow = libraryService.canBorrowLibraryUser(userName, LocalDate.now());
            boolean hasOverdue = libraryService.userHasOverdueBooks(userName, LocalDate.now());
            double fines = libraryService.getUserUnpaidFines(userName);
            
            System.out.println("\n--- Borrow Status for " + userName + " ---");
            System.out.println("Can Borrow: " + (canBorrow ? "YES" : "NO"));
            System.out.println("Has Overdue Items: " + (hasOverdue ? "YES" : "NO"));
            System.out.println("Unpaid Fines: " + String.format("%.2f", fines) + " NIS");
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    } //hello
    
    public static void main(String[] args) {
        LibraryMenu menu = new LibraryMenu();
        menu.start();
    }
}

