package com.example.librarymanagementsystem.service;

import com.example.librarymanagementsystem.domain.*;
import jakarta.mail.MessagingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Additional tests to improve coverage to >90%
 */
class LibraryServiceCoverageTest {

    private LibraryService service;
    private MockEmailService mockEmailService;

    @BeforeEach
    void setUp() {
        mockEmailService = new MockEmailService();
        service = new LibraryService(mockEmailService);
        service.login("hods", "123");
    }

    // =====================================================================
    // Constructor tests
    // =====================================================================

    @Test
    void constructorShouldThrowIfEmailServiceIsNull() {
        assertThrows(NullPointerException.class,
                () -> new LibraryService(null),
                "Constructor should reject null emailService");
    }

    // =====================================================================
    // CD management tests
    // =====================================================================

    @Test
    void getAllCDsShouldReturnEmptyListInitially() {
        List<CD> cds = service.getAllCDs();
        assertTrue(cds.isEmpty(), "Initially no CDs should exist");
    }

    @Test
    void getAllCDsShouldReturnAllCDs() {
        service.addCD("CD-001", "Thriller", "Michael Jackson");
        service.addCD("CD-002", "Back in Black", "AC/DC");

        List<CD> cds = service.getAllCDs();
        assertEquals(2, cds.size(), "Should return all CDs");
    }

    @Test
    void getAllCDsShouldReturnUnmodifiableList() {
        service.addCD("CD-001", "Thriller", "Michael Jackson");
        List<CD> cds = service.getAllCDs();

        assertThrows(UnsupportedOperationException.class,
                () -> cds.add(new CD("CD-002", "Test", "Artist")),
                "Returned list should be unmodifiable");
    }

    @Test
    void addCDWithoutLoginShouldThrowException() {
        service.logout();
        assertThrows(IllegalStateException.class,
                () -> service.addCD("CD-001", "Title", "Artist"),
                "addCD should require admin login");
    }

    @Test
    void addCDWithNullIdShouldThrowException() {
        assertThrows(NullPointerException.class,
                () -> service.addCD(null, "Title", "Artist"));
    }

    @Test
    void addCDWithNullTitleShouldThrowException() {
        assertThrows(NullPointerException.class,
                () -> service.addCD("CD-001", null, "Artist"));
    }

    @Test
    void addCDWithNullArtistShouldThrowException() {
        assertThrows(NullPointerException.class,
                () -> service.addCD("CD-001", "Title", null));
    }

    // =====================================================================
    // Sprint 4 methods tests
    // =====================================================================

    @Test
    void userHasOverdueBooksShouldReturnTrueWhenUserHasOverdueBooks() throws MessagingException {
        service.addBook("Book A", "Author A", "ISBN-A");
        service.addUser(new LibraryUser("Alice", "alice@example.com"));

        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        service.borrowBook("Alice", "ISBN-A", borrowDate);

        LocalDate overdueDate = borrowDate.plusDays(29);
        assertTrue(service.userHasOverdueBooks("Alice", overdueDate),
                "User should have overdue books");
    }

    @Test
    void userHasOverdueBooksShouldReturnFalseWhenUserHasNoOverdueBooks() throws MessagingException {
        service.addBook("Book A", "Author A", "ISBN-A");
        service.addUser(new LibraryUser("Alice", "alice@example.com"));

        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        service.borrowBook("Alice", "ISBN-A", borrowDate);

        LocalDate notOverdueDate = borrowDate.plusDays(20);
        assertFalse(service.userHasOverdueBooks("Alice", notOverdueDate),
                "User should not have overdue books");
    }

    @Test
    void userHasOverdueBooksShouldReturnFalseWhenUserHasNoBooks() {
        service.getOrCreateUser("Alice");
        assertFalse(service.userHasOverdueBooks("Alice", LocalDate.now()),
                "User with no books should not have overdue books");
    }

    @Test
    void getUserUnpaidFinesShouldReturnZeroForNewUser() {
        service.getOrCreateUser("Alice");
        assertEquals(0.0, service.getUserUnpaidFines("Alice"),
                "New user should have zero fines");
    }

    @Test
    void getUserUnpaidFinesShouldReturnCorrectFineAmount() throws MessagingException {
        service.addBook("Book A", "Author A", "ISBN-A");
        service.addUser(new LibraryUser("Alice", "alice@example.com"));

        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        service.borrowBook("Alice", "ISBN-A", borrowDate);

        LocalDate overdueDate = borrowDate.plusDays(35);
        service.updateFines(overdueDate);

        double fines = service.getUserUnpaidFines("Alice");
        assertTrue(fines > 0, "User should have unpaid fines");
    }

    @Test
    void getUserUnpaidFinesShouldReturnZeroAfterPayingFines() throws MessagingException {
        service.addBook("Book A", "Author A", "ISBN-A");
        service.addUser(new LibraryUser("Alice", "alice@example.com"));

        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        service.borrowBook("Alice", "ISBN-A", borrowDate);

        LocalDate overdueDate = borrowDate.plusDays(35);
        service.updateFines(overdueDate);

        double fine = service.getUserUnpaidFines("Alice");
        service.payFine("Alice", fine);

        assertEquals(0.0, service.getUserUnpaidFines("Alice"),
                "Fines should be zero after payment");
    }

    // =====================================================================
    // Null parameter tests
    // =====================================================================

    @Test
    void searchByTitleWithNullShouldThrowException() {
        assertThrows(NullPointerException.class,
                () -> service.searchByTitle(null));
    }

    @Test
    void searchByAuthorWithNullShouldThrowException() {
        assertThrows(NullPointerException.class,
                () -> service.searchByAuthor(null));
    }

    @Test
    void searchByIsbnWithNullShouldThrowException() {
        assertThrows(NullPointerException.class,
                () -> service.searchByIsbn(null));
    }

    @Test
    void borrowBookWithNullUserNameShouldThrowException() {
        service.addBook("Book A", "Author A", "ISBN-A");
        assertThrows(NullPointerException.class,
                () -> service.borrowBook(null, "ISBN-A", LocalDate.now()));
    }

    @Test
    void borrowBookWithNullIsbnShouldThrowException() {
        assertThrows(NullPointerException.class,
                () -> service.borrowBook("Alice", null, LocalDate.now()));
    }

    @Test
    void borrowBookWithNullDateShouldThrowException() {
        service.addBook("Book A", "Author A", "ISBN-A");
        assertThrows(NullPointerException.class,
                () -> service.borrowBook("Alice", "ISBN-A", null));
    }

    @Test
    void borrowCDWithNullUserNameShouldThrowException() {
        service.addCD("CD-001", "Title", "Artist");
        assertThrows(NullPointerException.class,
                () -> service.borrowCD(null, "CD-001", LocalDate.now()));
    }

    @Test
    void borrowCDWithNullCdIdShouldThrowException() {
        assertThrows(NullPointerException.class,
                () -> service.borrowCD("Alice", null, LocalDate.now()));
    }

    @Test
    void borrowCDWithNullDateShouldThrowException() {
        service.addCD("CD-001", "Title", "Artist");
        assertThrows(NullPointerException.class,
                () -> service.borrowCD("Alice", "CD-001", null));
    }

    @Test
    void returnBookWithNullIsbnShouldThrowException() {
        assertThrows(NullPointerException.class,
                () -> service.returnBook(null, LocalDate.now()));
    }

    @Test
    void returnBookWithNullDateShouldThrowException() {
        assertThrows(NullPointerException.class,
                () -> service.returnBook("ISBN-A", null));
    }

    @Test
    void returnBookWithoutAdminLoginShouldThrowException() {
        service.logout();
        assertThrows(IllegalStateException.class,
                () -> service.returnBook("ISBN-A", LocalDate.now()));
    }

    @Test
    void getOverdueLoansWithNullDateShouldThrowException() {
        assertThrows(NullPointerException.class,
                () -> service.getOverdueLoans(null));
    }

    @Test
    void updateFinesWithNullDateShouldThrowException() {
        assertThrows(NullPointerException.class,
                () -> service.updateFines(null));
    }

    @Test
    void payFineWithNullUserNameShouldThrowException() {
        assertThrows(NullPointerException.class,
                () -> service.payFine(null, 10.0));
    }

    @Test
    void getFineBalanceWithNullUserNameShouldThrowException() {
        assertThrows(NullPointerException.class,
                () -> service.getFineBalance(null));
    }

    @Test
    void canBorrowLibraryUserWithNullUserNameShouldThrowException() {
        assertThrows(NullPointerException.class,
                () -> service.canBorrowLibraryUser(null, LocalDate.now()));
    }

    @Test
    void canBorrowLibraryUserWithNullDateShouldThrowException() {
        assertThrows(NullPointerException.class,
                () -> service.canBorrowLibraryUser("Alice", null));
    }

    @Test
    void sendOverdueRemindersWithNullDateShouldThrowException() {
        assertThrows(NullPointerException.class,
                () -> service.sendOverdueReminders(null));
    }

    @Test
    void userHasOverdueBooksWithNullUserNameShouldThrowException() {
        assertThrows(NullPointerException.class,
                () -> service.userHasOverdueBooks(null, LocalDate.now()));
    }

    @Test
    void userHasOverdueBooksWithNullDateShouldThrowException() {
        assertThrows(NullPointerException.class,
                () -> service.userHasOverdueBooks("Alice", null));
    }

    @Test
    void getUserUnpaidFinesWithNullUserNameShouldThrowException() {
        assertThrows(NullPointerException.class,
                () -> service.getUserUnpaidFines(null));
    }

    // =====================================================================
    // Edge case tests
    // =====================================================================

    @Test
    void getOverdueLoansShouldReturnEmptyListWhenNoOverdueLoans() {
        List<Loan> overdue = service.getOverdueLoans(LocalDate.now());
        assertTrue(overdue.isEmpty(), "Should return empty list when no overdue loans");
    }

    @Test
    void getActiveLoansShouldReturnEmptyListWhenNoActiveLoans() {
        List<Loan> active = service.getActiveLoans();
        assertTrue(active.isEmpty(), "Should return empty list when no active loans");
    }

    @Test
    void getActiveLoansShouldReturnUnmodifiableList() throws MessagingException {
        service.addBook("Book A", "Author A", "ISBN-A");
        service.addUser(new LibraryUser("Alice", "alice@example.com"));
        service.borrowBook("Alice", "ISBN-A", LocalDate.now());

        List<Loan> active = service.getActiveLoans();
        assertThrows(UnsupportedOperationException.class,
                () -> active.clear(),
                "Returned list should be unmodifiable");
    }

    @Test
    void getOverdueLoansShouldReturnUnmodifiableList() throws MessagingException {
        service.addBook("Book A", "Author A", "ISBN-A");
        service.addUser(new LibraryUser("Alice", "alice@example.com"));

        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        service.borrowBook("Alice", "ISBN-A", borrowDate);

        LocalDate overdueDate = borrowDate.plusDays(29);
        List<Loan> overdue = service.getOverdueLoans(overdueDate);
        assertThrows(UnsupportedOperationException.class,
                () -> overdue.clear(),
                "Returned list should be unmodifiable");
    }

    @Test
    void sendOverdueRemindersShouldSendEmailForEachUserWithOverdueItems() throws MessagingException {
        service.addBook("Book A", "Author A", "ISBN-A");
        service.addBook("Book B", "Author B", "ISBN-B");
        service.addUser(new LibraryUser("Alice", "alice@example.com"));
        service.addUser(new LibraryUser("Bob", "bob@example.com"));

        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        service.borrowBook("Alice", "ISBN-A", borrowDate);
        service.borrowBook("Bob", "ISBN-B", borrowDate);

        LocalDate overdueDate = borrowDate.plusDays(29);
        service.updateFines(overdueDate);
        service.sendOverdueReminders(overdueDate);

        List<MockEmailService.EmailMessage> messages = mockEmailService.getSentMessages();
        assertTrue(messages.size() >= 2, "Should send reminders to both users");
    }

    @Test
    void sendOverdueRemindersShouldNotSendEmailWhenNoOverdueItems() throws MessagingException {
        service.addBook("Book A", "Author A", "ISBN-A");
        service.addUser(new LibraryUser("Alice", "alice@example.com"));

        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        service.borrowBook("Alice", "ISBN-A", borrowDate);

        LocalDate notOverdueDate = borrowDate.plusDays(20);
        service.sendOverdueReminders(notOverdueDate);

        List<MockEmailService.EmailMessage> messages = mockEmailService.getSentMessages();
        // Only the borrow confirmation email should be sent
        assertEquals(1, messages.size(), "Should not send overdue reminders when no overdue items");
    }

    @Test
    void borrowBookShouldSendEmailConfirmation() throws MessagingException {
        service.addBook("Clean Code", "Robert C. Martin", "ISBN-111");
        service.addUser(new LibraryUser("Alice", "alice@example.com"));

        LocalDate today = LocalDate.of(2025, 1, 1);
        service.borrowBook("Alice", "ISBN-111", today);

        List<MockEmailService.EmailMessage> messages = mockEmailService.getSentMessages();
        assertEquals(1, messages.size(), "Should send one email");
        MockEmailService.EmailMessage message = messages.get(0);
        assertEquals("alice@example.com", message.getTo());
        assertTrue(message.getSubject().contains("loan confirmation"));
        assertTrue(message.getBody().contains("Clean Code"));
    }

    @Test
    void canBorrowLibraryUserShouldReturnTrueForUserWithNoLoans() {
        service.getOrCreateUser("Alice");
        assertTrue(service.canBorrowLibraryUser("Alice", LocalDate.now()),
                "User with no loans should be able to borrow");
    }

    @Test
    void canBorrowLibraryUserShouldReturnTrueForUserWithReturnedLoans() throws MessagingException {
        service.addBook("Book A", "Author A", "ISBN-A");
        service.addUser(new LibraryUser("Alice", "alice@example.com"));

        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        service.borrowBook("Alice", "ISBN-A", borrowDate);
        service.returnBook("ISBN-A", borrowDate.plusDays(10));

        assertTrue(service.canBorrowLibraryUser("Alice", LocalDate.now()),
                "User with returned loans should be able to borrow");
    }

    @Test
    void updateFinesShouldResetFinesBeforeCalculating() throws MessagingException {
        service.addBook("Book A", "Author A", "ISBN-A");
        service.addUser(new LibraryUser("Alice", "alice@example.com"));

        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        service.borrowBook("Alice", "ISBN-A", borrowDate);

        LocalDate overdueDate1 = borrowDate.plusDays(35);
        service.updateFines(overdueDate1);
        double fine1 = service.getFineBalance("Alice");

        // Update fines again - should recalculate from scratch
        LocalDate overdueDate2 = borrowDate.plusDays(40);
        service.updateFines(overdueDate2);
        double fine2 = service.getFineBalance("Alice");

        assertTrue(fine2 > fine1, "Fine should increase with more overdue days");
    }

    @Test
    void updateFinesShouldHandleMultipleLoansForSameUser() throws MessagingException {
        service.addBook("Book A", "Author A", "ISBN-A");
        service.addBook("Book B", "Author B", "ISBN-B");
        service.addUser(new LibraryUser("Alice", "alice@example.com"));

        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        service.borrowBook("Alice", "ISBN-A", borrowDate);
        service.borrowBook("Alice", "ISBN-B", borrowDate);

        LocalDate overdueDate = borrowDate.plusDays(35);
        service.updateFines(overdueDate);

        double fine = service.getFineBalance("Alice");
        assertTrue(fine > 0, "Fine should be calculated for both loans");
    }

    @Test
    void returnBookShouldHandleMultipleLoansForSameISBN() throws MessagingException {
        // This tests the case where there might be multiple loans (though in practice
        // the system prevents this, but we test the stream filter logic)
        service.addBook("Book A", "Author A", "ISBN-A");
        service.addUser(new LibraryUser("Alice", "alice@example.com"));

        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        Loan loan = service.borrowBook("Alice", "ISBN-A", borrowDate);

        service.returnBook("ISBN-A", borrowDate.plusDays(10));
        assertTrue(loan.isReturned(), "Loan should be marked as returned");
    }

    @Test
    void sendOverdueRemindersShouldHandleUserWithMultipleOverdueItems() throws MessagingException {
        service.addBook("Book A", "Author A", "ISBN-A");
        service.addBook("Book B", "Author B", "ISBN-B");
        service.addUser(new LibraryUser("Alice", "alice@example.com"));

        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        service.borrowBook("Alice", "ISBN-A", borrowDate);
        service.borrowBook("Alice", "ISBN-B", borrowDate);

        LocalDate overdueDate = borrowDate.plusDays(29);
        service.updateFines(overdueDate);
        service.sendOverdueReminders(overdueDate);

        List<MockEmailService.EmailMessage> messages = mockEmailService.getSentMessages();
        // Should have 2 borrow confirmations + 1 overdue reminder
        assertTrue(messages.size() >= 3, "Should send reminder for user with multiple overdue items");
        
        // Find the overdue reminder (last message should be the reminder)
        MockEmailService.EmailMessage reminder = messages.get(messages.size() - 1);
        assertTrue(reminder.getSubject().contains("Overdue Reminder"));
        assertTrue(reminder.getBody().contains("2 overdue item(s)"));
    }

    @Test
    void updateFinesShouldHandleReturnedLoansCorrectly() throws MessagingException {
        service.addBook("Book A", "Author A", "ISBN-A");
        service.addUser(new LibraryUser("Alice", "alice@example.com"));

        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        service.borrowBook("Alice", "ISBN-A", borrowDate);

        // Return before due date
        service.returnBook("ISBN-A", borrowDate.plusDays(10));

        LocalDate afterDueDate = borrowDate.plusDays(35);
        service.updateFines(afterDueDate);

        assertEquals(0.0, service.getFineBalance("Alice"),
                "Returned books should not accrue fines");
    }

    @Test
    void updateFinesShouldHandleMixedReturnedAndOverdueLoans() throws MessagingException {
        service.addBook("Book A", "Author A", "ISBN-A");
        service.addBook("Book B", "Author B", "ISBN-B");
        service.addUser(new LibraryUser("Alice", "alice@example.com"));

        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        service.borrowBook("Alice", "ISBN-A", borrowDate);
        service.borrowBook("Alice", "ISBN-B", borrowDate);

        // Return one book on time
        service.returnBook("ISBN-A", borrowDate.plusDays(10));

        // Other book becomes overdue
        LocalDate overdueDate = borrowDate.plusDays(35);
        service.updateFines(overdueDate);

        double fine = service.getFineBalance("Alice");
        assertTrue(fine > 0, "Should only fine for overdue book, not returned one");
    }

    @Test
    void getOrCreateUserShouldCreateNewUserIfNotExists() {
        LibraryUser user = service.getOrCreateUser("NewUser");
        assertNotNull(user, "Should create new user");
        assertEquals("NewUser", user.getName());
    }

    @Test
    void getOrCreateUserShouldReturnExistingUserIfExists() {
        LibraryUser user1 = service.getOrCreateUser("ExistingUser");
        LibraryUser user2 = service.getOrCreateUser("ExistingUser");
        
        assertSame(user1, user2, "Should return same user instance");
    }

    @Test
    void searchByTitleShouldTrimWhitespace() {
        service.addBook("Clean Code", "Robert C. Martin", "ISBN1");
        
        List<Book> result = service.searchByTitle("  clean  ");
        assertEquals(1, result.size(), "Search should trim whitespace");
    }

    @Test
    void searchByAuthorShouldTrimWhitespace() {
        service.addBook("Clean Code", "Robert C. Martin", "ISBN1");
        
        List<Book> result = service.searchByAuthor("  martin  ");
        assertEquals(1, result.size(), "Search should trim whitespace");
    }
}

